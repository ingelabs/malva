package malva.java.lang;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import malva.TestCase;

/**
 * Regression test for a VM crash during heap compaction when the
 * monitor cache still refers to a dead object:
 * https://github.com/ingelabs/jamvm/issues/33
 *
 * This class deliberately does not end in "Test": the suite must not
 * run it directly. It is launched by monitor-cache-compaction-test.sh,
 * which runs it only on JamVM, with -Xcompactalways so that every GC
 * compacts the heap and the crash is deterministic.
 */
public class MonitorCacheCompaction extends TestCase {

  // Heap fields are not GC roots, so the address can be kept here
  // without keeping the object alive.
  private static long staleAddress;
  private static WeakReference<Object> probe;

  public static void testMonitorCacheCompaction() throws Exception {
    createDeadMonitor();
    clobberStack(64);

    // GC 1: the object dies; its (deflated) monitor stays in the cache
    System.gc();
    if (probe.get() != null) {
      logSkip("MonitorCacheCompaction: object not collected");
      return;
    }

    // GC 2: the dead address is now in a stack slot. A conservative GC
    // marks it as a root although no object lives there, and the
    // compaction threads the monitor's object pointer into dead memory.
    long addr = staleAddress;
    System.gc();

    // GC 3: the monitor's obj pointer is now an object header; using it
    // as an address crashes the VM.
    System.gc();

    // Reaching this point is the actual test; using addr here keeps
    // the stale address in a live stack slot across the collections
    assertTrue(addr != 0);
  }

  /**
   * Creates an object, inflates and deflates its monitor, records its
   * address and lets it become garbage.
   */
  private static void createDeadMonitor() throws Exception {
    // Garbage around the object, so that after it dies its memory is in
    // the middle of a free area (not the start of a heap chunk).
    byte[] before = new byte[256 * 1024];
    Object o = new Object();
    byte[] after = new byte[256 * 1024];

    // wait() inflates the monitor; leaving the block deflates it again,
    // but the monitor stays in JamVM's monitor cache pointing to o.
    synchronized (o) {
      o.wait(1);
    }

    // Read o's address: store it in an array and read the slot as a long
    Class<?> uc = Class.forName("sun.misc.Unsafe");
    Object unsafe = getUnsafe(uc);
    Method baseOffset = uc.getMethod("arrayBaseOffset", Class.class);
    Method getLong = uc.getMethod("getLong", Object.class, long.class);

    // Two elements: on 32-bit VMs the 8-byte read also takes the second,
    // null slot, so the extra bits read as zero
    Object[] holder = { o, null };
    long base = ((Integer) baseOffset.invoke(unsafe, Object[].class)).longValue();
    staleAddress = ((Long) getLong.invoke(unsafe, holder, Long.valueOf(base))).longValue();
    probe = new WeakReference<Object>(o);

    holder[0] = null;
    o = null;
    before = after = null;
  }

  /**
   * Overwrites the Java stack area used by createDeadMonitor(), so no
   * leftover copy of the object reference keeps it alive in GC 1.
   */
  private static long clobberStack(int depth) {
    long a = 0, b = 0, c = 0, d = 0, e = 0, f = 0, g = 0, h = 0;
    if (depth > 0)
      a = clobberStack(depth - 1);
    return a + b + c + d + e + f + g + h;
  }

  /**
   * Returns the Unsafe instance. It is read from the private static
   * field that holds it, because the OpenJDK class library hides
   * Unsafe.getUnsafe() from reflection. The field has a different
   * name in each class library, so it is found by its type.
   */
  private static Object getUnsafe(Class<?> unsafeClass) throws Exception {
    for (Field field : unsafeClass.getDeclaredFields()) {
      if (Modifier.isStatic(field.getModifiers()) && field.getType() == unsafeClass) {
        field.setAccessible(true);
        return field.get(null);
      }
    }
    fail("No static field of type sun.misc.Unsafe");
    return null;
  }

  public static void main(String[] args) throws Exception {
    testMonitorCacheCompaction();
  }
}
