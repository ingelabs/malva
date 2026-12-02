package malva.jni;

import malva.TestCase;

public class FindClassTest extends TestCase {
  static boolean initializerRan;

  static class InitializerRuns {
    static {
      initializerRan = true;
    }
  }

  static class InitializerException extends RuntimeException {
  }

  static class InitializerError extends Error {
  }

  static class InitializerThrowsException {
    static {
      if (true)
        throw new InitializerException();
    }
  }

  static class InitializerThrowsError {
    static {
      if (true)
        throw new InitializerError();
    }
  }

  // JNI FindClass must initialize the class it returns
  public static void testRunsClassInitializer() {
    findClass("malva/jni/FindClassTest$InitializerRuns");
    assertTrue(initializerRan);
  }

  public static void testWrapsInitializerException() {
    // An exception in the class initializer must be wrapped in an
    // ExceptionInInitializerError
    try {
      findClass("malva/jni/FindClassTest$InitializerThrowsException");
      fail("Expected ExceptionInInitializerError");
    } catch (ExceptionInInitializerError e) {
      Throwable t = e.getCause();
      assertTrue(t instanceof InitializerException);
    }

    // Once initialization has failed, further lookups must throw
    // NoClassDefFoundError
    assertThrows(new Block() {
      @Override public void run() {
        findClass("malva/jni/FindClassTest$InitializerThrowsException");
      }
    }, NoClassDefFoundError.class);
  }

  public static void testPropagatesInitializerError() {
    // An Error in the class initializer must not be wrapped
    assertThrows(new Block() {
      @Override public void run() {
        findClass("malva/jni/FindClassTest$InitializerThrowsError");
      }
    }, InitializerError.class);

    // Once initialization has failed, further lookups must throw
    // NoClassDefFoundError
    assertThrows(new Block() {
      @Override public void run() {
        findClass("malva/jni/FindClassTest$InitializerThrowsError");
      }
    }, NoClassDefFoundError.class);
  }

  static native void findClass(String name);

  public static void main(String[] args) {
    loadJniLibrary("FindClassTest");
    testRunsClassInitializer();
    testWrapsInitializerException();
    testPropagatesInitializerError();
  }
}
