package redsim.stats;

import java.nio.file.Path;

import redsim.traffic.*;

public class FlowStats {
    private int sourceCount;

    public FlowStats(int sourceCount){
        this.sourceCount = sourceCount;
    }
    public void recordDrop(int sourceID, String reason){

    }

    public void recordDeparture(int sourceID, int queuingDelayMs){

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

    public void printSummary(TrafficSource[] sources, int durationMs){

        
    }


    public void writeSummary(Path file, TrafficSource[] sources, int durationMs){
        
    }
}
