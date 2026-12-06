package redsim.stats;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

/**
 * Reduces each run (one seed folder made by scripts/run_seeds.sh) to one number per metric over the whole run,
 * then prints mean, median, 95th percentile and standard deviation of those numbers across the seeds:
 *   mean queueing delay, mean queue length, throughput, drop rate (drops / arrivals) and Jain's index.
 *
 * Run from code/: java -cp target/redsim.jar redsim.stats.SeedStats results/seeds [simDurationMs]
 */
public class SeedStats {
    static final double PACKET_BITS = 8000; // 1000-byte packets

    record Summary(double mean, double median, double p95, double std, int n) {}

    /** Population std; median and p95 interpolate linearly between the two nearest sorted values. */
    static Summary summarize(List<Double> values) {
        List<Double> xs = new ArrayList<>(values);
        Collections.sort(xs);
        int n = xs.size();
        double mean = xs.stream().mapToDouble(Double::doubleValue).sum() / n;
        double var = xs.stream().mapToDouble(x -> (x - mean) * (x - mean)).sum() / n;
        return new Summary(mean, percentile(xs, 0.5), percentile(xs, 0.95), Math.sqrt(var), n);
    }

    private static double percentile(List<Double> sorted, double p) {
        double pos = p * (sorted.size() - 1);
        int lo = (int) pos, hi = Math.min(lo + 1, sorted.size() - 1);
        return sorted.get(lo) + (pos - lo) * (sorted.get(hi) - sorted.get(lo));
    }

    public static void main(String[] args) throws IOException {
        Path root = Path.of(args.length > 0 ? args[0] : "results/seeds");
        double durationMs = args.length > 1 ? Double.parseDouble(args[1]) : 10000;

        System.out.println("config,metric,mean,median,p95,std,runs");
        for (Path cfg : sortedDirs(root)) {
            List<Double> delay = new ArrayList<>(), queue = new ArrayList<>(), thr = new ArrayList<>(),
                         dropRate = new ArrayList<>(), jain = new ArrayList<>();

            for (Path seed : sortedDirs(cfg)) {
                double delaySum = 0, queueSum = 0;
                long departures = 0, arrivals = 0, drops = 0;
                try (BufferedReader br = Files.newBufferedReader(seed.resolve("trace.csv"))) {
                    br.readLine(); // header
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] v = line.split(",", -1);
                        if (v[1].equals("DEPARTURE")) {
                            delaySum += Double.parseDouble(v[6]);
                            queueSum += Double.parseDouble(v[4]);
                            departures++;
                        } else if (v[1].equals("ARRIVAL")) {
                            arrivals++;
                            if (!v[7].equals("ADMIT")) drops++;
                        }
                    }
                }
                delay.add(delaySum / departures);
                queue.add(queueSum / departures);
                thr.add(departures * PACKET_BITS / (durationMs / 1000) / 1e6);
                dropRate.add(100.0 * drops / arrivals);
                for (String line : Files.readAllLines(seed.resolve("summary.csv")))
                    if (line.trim().startsWith("ALL")) {
                        String[] v = line.split(",");
                        jain.add(Double.parseDouble(v[v.length - 1].trim()));
                    }
            }

            String name = cfg.getFileName().toString();
            print(name, "delay_ms", summarize(delay));
            print(name, "queue_pkts", summarize(queue));
            print(name, "throughput_Mbps", summarize(thr));
            print(name, "drop_rate_pct", summarize(dropRate));
            print(name, "jain", summarize(jain));
        }
    }

    private static void print(String cfg, String metric, Summary s) {
        System.out.printf("%s,%s,%.4f,%.4f,%.4f,%.4f,%d%n", cfg, metric, s.mean(), s.median(), s.p95(), s.std(), s.n());
    }

    private static List<Path> sortedDirs(Path dir) throws IOException {
        try (Stream<Path> s = Files.list(dir)) {
            return s.filter(Files::isDirectory).sorted().toList();
        }
    }
}
