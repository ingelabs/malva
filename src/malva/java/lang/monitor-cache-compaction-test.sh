#!/bin/bash

# -Xcompactalways makes every GC compact the heap, which the test
# needs to crash deterministically. The flag is JamVM specific, so
# skip other VMs.
properties=$($JAVA -cp src malva.DumpSystemProperties)
if [ "$?" != "0" ]; then
  exit 1
fi

grep -qF 'java.vm.name=JamVM' <<< "$properties"
if [ "$?" != "0" ]; then
  echo "SKIP: $(basename "$0"): requires JamVM"
  exit 0
fi

# Expand $JAVA like scripts/suite, where it may include VM arguments
exec $JAVA -Xcompactalways -cp src malva.java.lang.MonitorCacheCompaction
