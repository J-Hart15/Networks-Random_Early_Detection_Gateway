package redsim.stats;

import java.nio.file.Path;

import redsim.config.*;
import redsim.traffic.*;

public class FlowStats {
    public FlowStats(int flowCount){

    }
    public void recordDrop(int flowId, String reason){

    }

    public void recordDeparture(int flowId, int queuingDelayMs){

    }

    static double jainIndex(double[] throughputs){
        return 0.0;
    }

    public void printSummary(TrafficSource[] sources, int durationMs){
        
    }


    public void writeSummary(Path file, TrafficSource[] sources, int durationMs){
        
    }
}
