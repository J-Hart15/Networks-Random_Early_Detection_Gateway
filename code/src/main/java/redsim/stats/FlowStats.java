package redsim.stats;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import java.io.PrintWriter;

import redsim.traffic.*;

public class FlowStats {
    private final Path flowStatsPath;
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
        if (n == 0) return 0.0;

        double sum = 0.0;
        double sumSquares = 0.0;

        for (double x : throughputs) {
            sum += x;
            sumSquares += x * x;
        }
        if (sumSquares == 0) return 0.0;
        return (sum * sum) / (n * sumSquares);
    }

    public void printSummary(TrafficSource[] sources, double simDurationMs){
        for (String row : summaryRows(sources, simDurationMs)) System.out.println(row);
    }

    public void writeSummary(TrafficSource[] sources, double simDuration){
        try {
            this.outWriter = new PrintWriter(flowStatsPath.toFile());
            for (String row : summaryRows(sources, simDuration)) outWriter.print(row + "\n");
        } catch (java.io.FileNotFoundException e) {
            throw new RuntimeException("Could not open flow stats file: " + flowStatsPath, e);
        }
        outWriter.close();
    }

    private List<String> summaryRows(TrafficSource[] sources, double simDuration){
        double[] throughputs = new double[sources.length];
        List<String> rows = new ArrayList<>();
        rows.add(String.format(Locale.ROOT, "%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s", "Source_ID", "Sent", "Delivered", "Retransmissions","Timeouts", "Rand_Drops", "Forced_Drops", "Overflow_Drops", "Avg_Queue_Delay(ms)", "Throughput(pkt/ms)", "Jain_Index"));

        //Total between all sourcs
        long sent = 0, delivered = 0, retrans = 0, timeouts = 0; 
        int rand = 0, forced = 0, overflow = 0, deps = 0;
        double delaySum = 0.0;

        for (TrafficSource source : sources){
            throughputs[source.getSourceID()] = source.getPacketsDelivered() / simDuration;
        }

        for (TrafficSource source : sources){
            int id = source.getSourceID();
            rows.add(String.format(Locale.ROOT, "%d,%d,%d,%d,%d,%d,%d,%d,%.5f,%.5f,", id, source.getPacketsSent(), source.getPacketsDelivered(), source.getRetransmissions(), source.getTimeouts(), randDrops[id], forcedDrops[id], overflowDrops[id], meanQueueDelay(queueDelaySumMs[id], departures[id]), throughputs[id]));

            sent += source.getPacketsSent();
            delivered += source.getPacketsDelivered();
            retrans += source.getRetransmissions();
            timeouts += source.getTimeouts();
            rand += randDrops[id];
            forced += forcedDrops[id];
            overflow += overflowDrops[id];
            deps += departures[id];
            delaySum += queueDelaySumMs[id];
        }
        rows.add(String.format(Locale.ROOT, "ALL,%d,%d,%d,%d,%d,%d,%d,%.5f,%.5f,%.5f",
                sent, delivered, retrans, timeouts, rand, forced, overflow, meanQueueDelay(delaySum, deps),
                delivered / simDuration, jainIndex(throughputs)));
        return align(rows);
    }

    private double meanQueueDelay(double sumDelay, int departures){
        if (departures == 0) return 0;
        double mean = sumDelay / (double) departures;
        return mean;
    }

    // Right-aligns every column with spaces so the CSV lines up in the console and in a plain editor
    private static List<String> align(List<String> rows) {
        List<String[]> table = new ArrayList<>();
        for (String row : rows) table.add(row.split(",", -1));

        int[] width = new int[table.get(0).length];
        for (String[] cells : table)
            for (int c = 0; c < cells.length; c++) width[c] = Math.max(width[c], cells[c].length());

        List<String> out = new ArrayList<>();
        for (String[] cells : table) {
            StringBuilder line = new StringBuilder();
            for (int c = 0; c < cells.length; c++) {
                if (c > 0) line.append(", ");
                line.append(String.format("%" + width[c] + "s", cells[c]));
            }
            out.add(line.toString());
        }
        return out;
    }
}
