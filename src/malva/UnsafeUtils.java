package malva;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import sun.misc.Unsafe;

public class UnsafeUtils {

  private static final Unsafe UNSAFE = findUnsafe();
  private static final long OBJ_ARRAY_BASE_OFFSET = UNSAFE.arrayBaseOffset(Object[].class);
  private static final boolean HAS_64_BIT_REFERENCES = UNSAFE.arrayIndexScale(Object[].class) == 8;

  // Two elements: with 4-byte references, the 8-byte read below also
  // takes the second, null slot
  private static final Object[] holder = new Object[2];

  /**
   * Returns the address of an object. The returned value is only
   * meaningful on VMs that store references as plain addresses, such
   * as JamVM. With compressed references (which is the default on
   * 64-bit HotSpot), the returned value is not an address.
   *
   * This method is not thread safe.
   */
  public static long addressOf(Object o) {
    // Read o's address: store it in an array and read the slot as a long
    holder[0] = o;
    long value = UNSAFE.getLong(holder, OBJ_ARRAY_BASE_OFFSET);
    holder[0] = null;

    if (HAS_64_BIT_REFERENCES)
      return value;

    // With 4-byte references, one half of the value is the reference
    // and the other the null slot (which half depends on the byte order)
    return (value >>> 32) | (value & 0xffffffffL);
  }

  /**
   * Returns the Unsafe instance. OpenJDK restricts Unsafe.getUnsafe()
   * calls to trusted callers and also hides the method from reflection,
   * so we read the private static field. The field has a different name
   * in each class library, so we locate it by type.
   */
  private static Unsafe findUnsafe() {
    try {
      for (Field field : Unsafe.class.getDeclaredFields()) {
        if (Modifier.isStatic(field.getModifiers()) && field.getType() == Unsafe.class) {
          field.setAccessible(true);
          return (Unsafe) field.get(null);
        }
      }
    } catch (IllegalAccessException e) {
      throw new AssertionError(e);
    }
    throw new AssertionError("No static field of type sun.misc.Unsafe");
  }
}