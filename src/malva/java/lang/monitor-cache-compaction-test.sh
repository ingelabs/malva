#!/bin/bash

# -Xcompactalways makes every GC compact the heap, which the test
# needs to crash deterministically. The flag is JamVM specific.
# @groups jamvm

# Expand $JAVA like scripts/suite, where it may include VM arguments
exec $JAVA -Xcompactalways -cp src malva.java.lang.MonitorCacheCompaction
