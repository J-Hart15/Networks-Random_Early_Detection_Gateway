#!/usr/bin/env bash
# Runs all three experiments. Run from code/: bash scripts/run_all_experiments.sh [config ...]
set -e
cd "$(dirname "$0")/.."            # always run from code/, wherever it's called from
mvn -q clean package               # builds target/redsim.jar and runs the tests

[ $# -eq 0 ] && set -- configs/exp*.properties   # no args = run every experiment
for cfg in "$@"; do
  echo "== $cfg"
  java -jar target/redsim.jar --config="$cfg"
done
