package malva.java.lang;

import malva.TestCase;

/**
 * Regression test for GC hangs after allocating large arrays:
 * https://github.com/ingelabs/jamvm/issues/37
 *
 * Run by large-array-gc-test.sh, once per size, with a 2GB heap.
 */
public class LargeArrayGC extends TestCase {

  private static final int ONE_MB = 1 << 20;

  public static void main(String[] args) {
    allocate(ONE_MB);
    allocate(128 * ONE_MB);
    try {
      allocate(Integer.parseInt(args[0]));
    } catch (OutOfMemoryError e) {
      // The VM may reject an allocation this large,
      // but it must not hang.
    }

    allocate(ONE_MB);
  }

  private static void allocate(int length) {
    byte[] a = new byte[length];
    a[length - 1] = 42;

    System.gc();

    assertEquals(length, a.length);
    assertTrue(a[length - 1] == 42);
  }
}
