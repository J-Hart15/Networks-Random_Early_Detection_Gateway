#!/usr/bin/env bash
# Live demo: RED trace streaming, then RED vs Drop Tail on the same workload.
# Run from anywhere: bash scripts/demo.sh
set -e
cd "$(dirname "$0")/.."
#mvn -q clean package               # builds target/redsim.jar and runs the tests

pause() { read -rp $'\n-- press Enter to continue --\n'; }

echo "== 1. 300 ms run: RED"
pause
java -jar target/redsim.jar --config=configs/exp2-red.properties --demoRun=true --outputDir=results/demo/red --simDuration=300

echo "== 2. Same workload and buffer: Drop Tail"
pause
java -jar target/redsim.jar --config=configs/exp2-droptail.properties --demoRun=true --outputDir=results/demo/droptail --simDuration=300

echo
echo "Traces and summaries: results/demo/{red,droptail}/"
