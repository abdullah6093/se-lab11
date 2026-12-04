#!/usr/bin/env bash
# compile and run all four tasks
cd "$(dirname "$0")"
javac --release 8 -Xlint:-options -d bin src/concurrency/*.java || exit 1
for c in NumbersAndSquares SharedCounter SharedListDemo BankSimulation; do
  echo "== $c"
  java -cp bin concurrency.$c
done
