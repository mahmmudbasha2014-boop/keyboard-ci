#!/usr/bin/env python3
"""Print the tap coordinates of a key from the KeyPadDump logcat lines."""
import sys

dump, label = sys.argv[1], sys.argv[2]
best = None
for line in open(dump, encoding='utf-8', errors='replace'):
    parts = line.strip().split()
    if len(parts) >= 4 and parts[0] == 'KEY':
        # KEY <label> <x> <y>
        if parts[1] == label:
            best = (parts[2], parts[3])
if best is None:
    sys.exit(1)
print(best[0], best[1])
