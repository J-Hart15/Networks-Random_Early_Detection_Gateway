#!/usr/bin/env bash
# Runs each experiment config over several seeds and prints mean and std of the ALL row of summary.csv.
# Run from code/: bash scripts/run_seeds.sh [config ...]     seeds: SEEDS="1 2 3" bash scripts/run_seeds.sh
# Each run goes to results/seeds/<config>/seed<N>/; the table is also saved to results/seeds/seed_summary.csv
set -e
cd "$(dirname "$0")/.."
mvn -q clean package

SEEDS=${SEEDS:-"42 43 44 45 46"}
[ $# -eq 0 ] && set -- configs/exp*.properties
out=results/seeds
mkdir -p "$out"

for cfg in "$@"; do
  name=$(basename "$cfg" .properties)
  for s in $SEEDS; do
    echo "== $name seed=$s"
    java -jar target/redsim.jar --config="$cfg" --seed="$s" --outputDir="$out/$name/seed$s" > /dev/null
  done
done

# ALL row columns: 3 Delivered, 6-8 Rand/Forced/Overflow drops, 9 Avg delay (ms), 10 Throughput (pkt/ms), 11 Jain
{
  echo "config,seeds,delivered_mean,delivered_std,drops_mean,drops_std,delay_ms_mean,delay_ms_std,thr_Mbps_mean,thr_Mbps_std,jain_mean,jain_std"
  for cfg in "$@"; do
    name=$(basename "$cfg" .properties)
    cat "$out/$name"/seed*/summary.csv | awk -F' *, *' -v name="$name" '
      $1 ~ /ALL/ {
        n++; v[1]=$3; v[2]=$6+$7+$8; v[3]=$9; v[4]=$10*8; v[5]=$11   # pkt/ms * 8000 bit / 1000 = Mbps
        for (i = 1; i <= 5; i++) { s[i] += v[i]; q[i] += v[i] * v[i] }
      }
      END {
        printf "%s,%d", name, n
        for (i = 1; i <= 5; i++) { m = s[i] / n; var = q[i] / n - m * m; sd = var > 0 ? sqrt(var) : 0; printf ",%.4f,%.4f", m, sd }
        print ""
      }'
  done
} | tee "$out/seed_summary.csv" | column -t -s,

# Pooled mean / median / p95 / std per metric (delay, queue, throughput, drop rate, Jain) for the report
java -cp target/redsim.jar redsim.stats.SeedStats "$out" > "$out/pooled_stats.csv"
echo "pooled stats: $out/pooled_stats.csv"
