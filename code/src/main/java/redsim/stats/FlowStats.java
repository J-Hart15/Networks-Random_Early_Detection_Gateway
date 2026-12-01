package redsim.stats;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;

import redsim.traffic.*;

public class FlowStats {
    private Path flowStatsPath;
    private PrintWriter outWriter;

    private final int[] randDrops;
    private final int[] forcedDrops;
    private final int[] overflowDrops;
    private final int[] departures;
    private final double[] queueDelaySumMs;

    public FlowStats(int sourceCount, Path flowStatsPath){
        this.flowStatsPath = flowStatsPath;

        randDrops = new int[sourceCount];
        forcedDrops = new int[sourceCount];
        overflowDrops = new int[sourceCount];
        departures = new int[sourceCount];
        queueDelaySumMs = new double[sourceCount];

        try {
            this.outWriter = new PrintWriter(flowStatsPath.toFile());
        } catch (java.io.FileNotFoundException e) {
            throw new RuntimeException("Could not open flow stats file: " + flowStatsPath, e);
        }
        outWriter.printf(Locale.ROOT, "%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s\n", "Source_ID", "Sent", "Delivered", "Retransmissions","Timeouts", "Rand_Drops", "Forced_Drops", "Overflow_Drops", "Avg_Queue_Delay(ms)", "Throughput(pkt/s)", "Jain_Index");
    }
    public void recordDrop(double timeMs, int sourceID, String reason){
        switch (reason) {
            case "RAND_DROP" -> randDrops[sourceID]++;
            case "FORCED_DROP" -> forcedDrops[sourceID]++;
            case "BUFFER_FULL" -> overflowDrops[sourceID]++;
            default -> throw new IllegalArgumentException("unknown drop reason: " + reason);
        }
    }

    public void recordDeparture(int sourceID, double queuingDelayMs){
        departures[sourceID]++;
        queueDelaySumMs[sourceID] += queuingDelayMs;
    }

    static double jainIndex(double[] throughputs){
        int n = throughputs.length;
        if (n == 0) {
            return 0.0; // or handle as per your needs
        }
        double sum = 0.0;
        double sumSquares = 0.0;

        for (double x : throughputs) {
            sum += x;
            sumSquares += x * x;
        }
        return (sum * sum) / (n * sumSquares);
    }

    public void printSummary(TrafficSource[] sources){
        try (BufferedReader br = new BufferedReader(new FileReader(flowStatsPath.toFile()))) {
            br.readLine(); //SKip Header
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
                Thread.sleep(5);                      // small delay so it's readable;
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
    }

    public void writeSummary(Path file, TrafficSource[] sources, double simDuration){
        for (String row : summaryRows(sources, simDuration)) outWriter.print(row);
    }

    private List<String> summaryRows(TrafficSource[] sources, double simDuration){
        double[] throughputs = new double[sources.length];
        List<String> rows = new ArrayList<>();

        for (TrafficSource source : sources){
            throughputs[source.getSourceID()] = source.getPacketsDelivered() / simDuration;
        }

        return rows;
    }
}
