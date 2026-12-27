package malva.java.lang.invoke;

import java.lang.reflect.Method;

import malva.TestCase;

/**
 * Regression test for a stale reference returned by ldc of a MethodHandle
 * or MethodType constant after heap compaction:
 * https://github.com/ingelabs/jamvm/issues/36
 *
 * javac does not emit ldc of these constants, so the ldc instructions are
 * in LdcConstants.jasm. java.lang.invoke is only used through reflection,
 * so that the test compiles without it.
 *
 * Run by ldc-constant-compaction-test.sh.
 */
public class LdcConstantCompaction extends TestCase {

  private static Object[] garbage;

  public static void testLdcConstantCompaction() throws Exception {
    Class<?> mhClass, mtClass;
    try {
      mhClass = Class.forName("java.lang.invoke.MethodHandle");
      mtClass = Class.forName("java.lang.invoke.MethodType");
    } catch (ClassNotFoundException e) {
      logSkip("LdcConstantCompaction: no java.lang.invoke");
      return;
    }
    Method invokeWithArguments = mhClass.getMethod("invokeWithArguments", Object[].class);

    // Heap grows upwards. Create some garbage below the constants,
    // so that they slide down when the heap is compacted.
    garbage = new Object[200000];
    for (int i = 0; i < garbage.length; i++)
      garbage[i] = new int[4];

    createConstants();
    garbage = null;

    for (int round = 0; round < 5; round++) {
      System.gc();

      // Allocate, so that the space the constants moved from is reused
      Object[] filler = new Object[100000];
      for (int i = 0; i < filler.length; i++)
        filler[i] = new long[2];

      Object handle = LdcConstants.mh();
      assertTrue(mhClass.isInstance(handle));
      assertEquals(Integer.valueOf(42), invokeWithArguments.invoke(handle, new Object[] { new Object[0] }));

      Object type = LdcConstants.mt();
      assertTrue(mtClass.isInstance(type));
      assertEquals("(LdcConstants)long", type.toString());
    }
  }

  /**
   * Runs the ldc instructions for the first time, which creates the
   * constants. This runs in a separate method so that no copy of the
   * references is left in the caller's frame, which would keep the
   * objects from moving during compaction.
   */
  private static void createConstants() {
    LdcConstants.mh();
    LdcConstants.mt();
  }

  public static void main(String[] args) throws Exception {
    testLdcConstantCompaction();
  }
}