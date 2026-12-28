#!/bin/bash

# Runs the test once per size, each in a separate VM.
#
#   1G-1K, 1G-16, 1G   around the heap block size limit, just below 1GB.
#   2G-32              on 64-bit JamVM, rounding up the block size
#                      overflowed an int for byte[] sizes from 2G-39
#                      to 2G-25 (the largest it accepts)
#
for size in 1073740800 1073741808 1073741824 2147483616; do
  if ! $JAVA -Xmx2g -cp src malva.java.lang.LargeArrayGC $size; then
    echo "LargeArrayGC failed with size $size"
    exit 1
  fi
done
