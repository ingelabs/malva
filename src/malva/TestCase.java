package malva;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class TestCase {
  protected static <T, V> List<V> transform(T[] values, Transformer<T, V> transformer) {
    return transform(Arrays.asList(values), transformer);
  }

  protected static <T, V> List<V> transform(List<T> values, Transformer<T, V> transformer) {
    List<V> result = new ArrayList<V>();
    for (T value : values) {
      result.add(transformer.transform(value));
    }
    return result;
  }
  protected interface Transformer<T, V> {
    V transform(T value);
  }

  protected interface Block {
    void run() throws Throwable;
  }

  protected static void assertThrows(Block block, Class<? extends Throwable> expected) {
    try {
      block.run();
    } catch (Throwable actual) {
      if (expected.isInstance(actual))
        return;
    }
    fail("Expected " + expected.getCanonicalName() + " to be thrown");
  }

  protected static void assertTrue(boolean actual) {
    assertEquals(true, actual);
  }

  protected static void assertFalse(boolean actual) {
    assertEquals(false, actual);
  }

  protected static <T extends Comparable<? super T>> void assertEqualsUnordered(Collection<T> expected, Collection<T> actual) {
    List<T> e = new ArrayList<T>(expected);
    Collections.sort(e);
    List<T> a = new ArrayList<T>(actual);
    Collections.sort(a);
    assertEquals(e, a);
  }

  protected static void assertEquals(int[] expected, int[] actual) {
    if (expected == null && actual == null)
      return;

    if (expected == null || actual == null) {
      fail("Expected " + expected + ", but was: " + actual);
      return;
    }

    assertEquals(toList(expected), toList(actual));
  }

  protected static List<Integer> toList(int[] array) {
    if (array == null)
      return null;
    List<Integer> result = new ArrayList<Integer>();
    for (int i = 0; i < array.length; i++)
      result.add(array[i]);
    return result;
  }

  protected static void assertEquals(Object expected, Object actual) {
    if (expected == actual)
       return;

    if (expected == null || !expected.equals(actual))
      fail("Expected " + expected + ", but was: " + actual);
  }

  protected static void assertNull(Object o) {
    if (o != null)
       fail("Expected null, but was: " + o);
  }

  protected static void assertNotNull(Object o) {
    if (o == null)
       fail("Expected non-null, but was: null");
  }

  protected static void fail(String s) {
    throw new AssertionError(s);
  }

  protected static File nativeHelper(String name) {
    String dir = System.getenv("MALVA_NATIVE_DIR");
    if (dir == null)
      fail("MALVA_NATIVE_DIR is not set");
    return new File(dir, name);
  }

  protected static void loadJniLibrary(String name) {
    String dir = System.getenv("MALVA_NATIVE_DIR");
    if (dir == null)
      fail("MALVA_NATIVE_DIR is not set");
    System.load(new File(dir, "jni/lib" + name + ".so").getAbsolutePath());
  }

  protected static boolean isOpenJdk() {
    String runtimeName = System.getProperty("java.runtime.name");
    String vmName = System.getProperty("java.vm.name");
    return (runtimeName != null && runtimeName.indexOf("OpenJDK") != -1)
        || (vmName != null && vmName.indexOf("OpenJDK") != -1);
  }

  protected static int javaFeatureVersion() {
    // Use java.specification.version which always contains either "1.x"
    // (x <= 8) or just "x" (>= 9), unlike java.version which may carry
    // update/patch suffixes ("1.8.0_292", "21-ea", etc.).
    String version = System.getProperty("java.specification.version");
    if (version.startsWith("1."))
      version = version.substring(2);
    return Integer.parseInt(version);
  }

  protected static void logSkip(String reason) {
    System.err.println("SKIP: " + reason);
  }
}
