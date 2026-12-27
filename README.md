# Malva

Malva is a lightweight test suite for alternative Java Virtual Machines
(JVMs) and class libraries.

It focuses on core Java APIs, JVM behaviour and interactions between the
virtual machine, the class library and the underlying operating system.
Its primary purpose is to detect compatibility problems and regressions
while making failures easy to reproduce and diagnose.

## Why Malva?

Many Java test frameworks rely on facilities such as annotations, reflection
and dynamic class loading. These are precisely some of the facilities that a
JVM or class library developer may be trying to test.

Malva deliberately avoids dependencies on frameworks such as JUnit. Each
Java test is an ordinary class with a `main()` method, and each test class
runs in a separate JVM. This helps isolate failures, including JVM crashes,
and allows developers to reproduce individual failures without the full test
suite.

## Requirements

Malva currently uses Java 6 as its baseline for compatibility with GNU
Classpath.

To build and run the suite you need:

- GNU make and Bash.
- A Java compiler supporting `-source 1.6 -target 1.6` (for example, `javac`
  from JDK 8 or JDK 11).
- A `java` command to run the bundled bytecode assembler during the build
  (must support Java 8).
- A Java runtime (JVM + class library) to be tested. It does not need to
  come from the same Java implementation as the compiler.
- A C compiler and JNI development headers for the native tests.

The build attempts to locate JNI headers automatically. Set `JAVA_HOME` to
a suitable JDK if necessary, or provide the include flags explicitly via
`JNI_CFLAGS`.

## Using Malva

### Building and running the suite

To compile the test suite and run it:

```sh
make check
```

By default, the runner stops at the first failure. To run all selected tests
and obtain a summary even if some fail:

```sh
make checkall
```

Run `make` to build without running the tests, `make clean` to remove
generated files.

The following variables can be used to configure the build and the runner:

| Variable            | Purpose                                               |
| ------------------- | ----------------------------------------------------- |
| `JAVA`              | JVM under test (default `java`)                       |
| `JAVAC`             | Java compiler (default `javac`)                       |
| `JASM`              | bytecode assembler (default `java -jar tools/asmtools/asmtools.jar jasm`) |
| `CC`                | C compiler for the native helpers (default `cc`)      |
| `JAVA_HOME`         | location of JDK providing JNI headers (optional)      |
| `JNI_CFLAGS`        | JNI header flags (autodetected)                       |
| `SUITE_SKIP_GROUPS` | test groups to skip                                   |
| `V`                 | set to `1` for verbose build output                   |

Any of these can be set on the command line, for example:

```sh
make check JAVAC=ecj JAVA='jamvm -Xmx128m' SUITE_SKIP_GROUPS=slow
```

### Running a single test

To run a single test, build the suite (`make`) and launch the test
class directly using the JVM under test:

```sh
jamvm -cp src malva.java.lang.StringTest
```

Tests that use native helpers also need `MALVA_NATIVE_DIR` set to the
absolute path of `build/native`.

## Writing tests

### Java tests

Place Java tests in `src/malva/`, following the existing package structure.
Standalone test classes must have names ending in `Test` and provide a
public static `main(String[] args)` method.

The runner discovers the compiled `*Test.class` files automatically and
launches each test in a separate JVM.

Tests can extend `malva.TestCase` to use the assertion helpers:

```java
package malva.java.lang;

import malva.TestCase;

public class ExampleTest extends TestCase {
  public static void main(String[] args) {
    assertEquals("abc", "ab" + new String("c"));
    assertTrue("abc".startsWith("a"));
  }
}
```

A test succeeds when it exits with status zero. Failed assertions throw an
`AssertionError`, causing the process to exit with a non-zero status.

### Bytecode

Some tests need bytecode that a Java compiler cannot generate, or that
must not depend on the compiler used. This code can be written in `.jasm`
files, and is automatically assembled using Jasm, the assembler from
[AsmTools](tools/asmtools/README).

### Shell tests

Shell tests live alongside Java tests under `src/`. Their names must end
in `test.sh`. The suite runs them using Bash.

Shell tests are useful for testing different JVM options, coordinating
multiple invocations, or checking process exit behaviour. They should use
the exported `JAVA` variable to invoke the JVM under test (unquoted, since
it may include JVM options), and return a non-zero exit status on failure.

Java test classes intended to be run exclusively from shell tests should
avoid the `Test` suffix in their class names.

### Native helpers

Native executables are built from C sources in `native/` and placed in
`build/native/`. Java tests extending `TestCase` can locate them using
`nativeHelper("name")`.

JNI test libraries are built from C sources in `native/jni/`. For example,
`native/jni/FooTest.c` produces `build/native/jni/libFooTest.so`, which can be
loaded from a test using `loadJniLibrary("FooTest")`.

The `.so` suffix is used on all supported platforms, including macOS,
because the libraries are loaded by explicit path.

### Test groups

Tests can declare one or more groups using a comment in their source file.

Java:

```java
// @groups display slow
```

Shell:

```sh
# @groups display slow
```

Use whitespace to separate group names in declarations. Tests that do not
declare a group are run normally.

To exclude tests belonging to particular groups, set `SUITE_SKIP_GROUPS`:

```sh
make checkall SUITE_SKIP_GROUPS='display,slow'
```

Group names in `SUITE_SKIP_GROUPS` can be separated by commas or spaces.
A test is skipped if it belongs to any of the excluded groups.

Group filtering takes place in the external shell runner, before a test
process is started. It does not depend on Java annotations or reflection.
Malformed `@groups` declarations detected by the runner are reported as
test failures.

The following predefined groups are automatically disabled if their
requirements are not met:

- `classpath`: requires GNU Classpath
- `jamvm`: requires JamVM
- `display`: requires a display and a working AWT toolkit

## Project history

Malva was originally developed by Pekka Enberg. This repository is based on
the [original Malva repository](https://github.com/jatovm/malva), which was
archived in September 2021.

This project is actively maintained by INGELABS and is used for automated
regression testing of [JamVM](https://github.com/ingelabs/jamvm) and
[Classpath](https://github.com/ingelabs/classpath).

## License

Copyright (C) 2010 Pekka Enberg\
Copyright (C) 2023-2026 Ingelabs S.L.

Malva is licensed under the Apache License, Version 2.0. See
[LICENSE](LICENSE) for details.
