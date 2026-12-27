#!/bin/bash

# Regression test for stale ldc references in JamVM.
# @groups jamvm

# Force heap compaction on every GC
exec $JAVA -Xcompactalways -cp src malva.java.lang.invoke.LdcConstantCompaction
