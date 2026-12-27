# External programs
JAVA	?= java
JAVAC	?= javac
CC	?= cc

export JAVA

# Make the build silent by default
V =
ifeq ($(strip $(V)),)
	E = @echo
	Q = @
else
	E = @\#
	Q =
endif
export E Q

SRC := $(shell find src -name '*.java')
NATIVE_SRC := $(wildcard native/*.c)
NATIVE_OUTPUT_DIR := build/native
NATIVE_HELPERS := $(patsubst native/%.c,$(NATIVE_OUTPUT_DIR)/%,$(NATIVE_SRC))

# JNI test libraries, one per test:
# native/jni/FooTest.c -> build/native/jni/libFooTest.so
# .so extension is used on all platforms; libraries are loaded with System.load()
JNI_SRC := $(wildcard native/jni/*.c)
JNI_OUTPUT_DIR := $(NATIVE_OUTPUT_DIR)/jni
JNI_LIBS := $(patsubst native/jni/%.c,$(JNI_OUTPUT_DIR)/lib%.so,$(JNI_SRC))

ifndef JNI_CFLAGS
JNI_CFLAGS := $(shell JAVAC='$(JAVAC)' JAVA_HOME='$(JAVA_HOME)' sh ./print_jni_cflags.sh)
endif

MALVA_NATIVE_DIR := $(abspath $(NATIVE_OUTPUT_DIR))
export MALVA_NATIVE_DIR

all: compile-classes native-helpers jni-libs

compile-classes: $(SRC)
	$(E) "  JAVAC   " $?
	$(Q) $(JAVAC) -g -Xlint:unchecked -source 1.6 -target 1.6 -encoding utf8 -cp src $?
	$(Q) touch compile-classes

native-helpers: $(NATIVE_HELPERS)

$(NATIVE_OUTPUT_DIR)/%: native/%.c | $(NATIVE_OUTPUT_DIR)
	$(E) "  CC      " $<
	$(Q) $(CC) $(CPPFLAGS) $(CFLAGS) $(LDFLAGS) -o $@ $< $(LDLIBS)

$(NATIVE_OUTPUT_DIR):
	$(Q) mkdir -p $@

jni-libs: $(JNI_LIBS)

$(JNI_OUTPUT_DIR)/lib%.so: native/jni/%.c | $(JNI_OUTPUT_DIR)
ifeq ($(strip $(JNI_CFLAGS)),)
	$(error Could not locate JNI headers. Export JAVA_HOME or set JNI_CFLAGS)
endif
	$(E) "  CC      " $<
	$(Q) $(CC) $(CPPFLAGS) $(JNI_CFLAGS) $(CFLAGS) -shared -fPIC $(LDFLAGS) -o $@ $< $(LDLIBS)

$(JNI_OUTPUT_DIR):
	$(Q) mkdir -p $@

check: all
	$(E) "  CHECK"
	$(Q) ./scripts/suite

checkall: all
	$(E) "  CHECK"
	$(Q) SUITE_RUN_ALL=1 ./scripts/suite

clean:
	$(E) "  CLEAN"
	$(Q) - find src/ -name "*.class" | xargs rm -f
	$(Q) rm -f compile-classes
	$(Q) rm -rf build

.PHONY: all native-helpers jni-libs check checkall clean
