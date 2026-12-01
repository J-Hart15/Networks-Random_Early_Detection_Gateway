package redsim.config;

import java.util.random.RandomGenerator;

/**
 * @param wq                       queue weight for the EWMA, in (0, 1]
 * @param minTh                    minimum threshold for avg, in packets
 * @param maxTh                    maximum threshold for avg, in packets, greater than minTh
 * @param maxP                     maximum value of pb, in (0, 1]
 * @param typicalTransmissionTime  s, the transmission time of a typical packet, in seconds
 */
public class ConfigFile {
    // Main: run setup
    public final long seed;                  // master Random -> seeds for RED and each source
    public final String queueType;           // picks RedQueue or DropTailAlgorithm
    public final int sourceCount;            // how many TrafficSources to build; FlowStats(sourceCount)

    // DiscreteEventSimulator
    public final int simDuration;            // ms, end time of the run

    // CsvTraceWriter / FlowStats (paths built in Main)
    public final String outputDir;           // trace.csv and summary.csv go here
    public final String traceFile;
    public final String statsFile;

    // if demo console output
    public final boolean demoRun;            // true = print queue status while running

    // Queue: RedQueue and DropTailAlgorithm
    //Need to add to RedAlgorithm
    public final int qBufferSize;            // packets; same capacity for both disciplines

    // RedAlgorithm
    public final double wq;
    public final double minTh;
    public final double maxTh;
    public final double maxP;
    public final double typicalTransmissionTime;  // seconds, derived: packetSizeBytes * 8 / linkBps

    // Sink
    public final int sinkGatewayPropDelay;   // ms, ACK travel time from sink to gateway

    // TrafficSource (index i = flow id)
    public final int[] sourceChannelDataRateInbps;       // constructor
    public final int[] sourcePacketTravelTimeToGateway;  // constructor, ms
    public final String[] sourceModel;                   // POISSON -> poissonTraffic, PARETO -> paretoTraffic

    //TODO: Some of these are set in the Traffic Source file, may need to call to this file.
    public final double[] sourcePacketsPerSecond;        // both traffic setters
    public final double[] sourceParetoAlpha;             // paretoTraffic only; 0 for Poisson
    public final int packetSizeBytes;                    // both traffic setters (also feeds typicalTransmissionTime)
    

    public ConfigFile(String configPath, String[] args) {
        // local variables to allow mutability while parsing args to overwrite the default config
        double wq;
        double minTh;
        double maxTh;
        double maxP;
        double typicalTransmissionTime;
        RandomGenerator random;

        long seed;
        int sourceCount;
        String outputDir;

        // overwrite with args
        if (args.length !=0) {
            for(String arg : args) {
                continue;
            }
        }

        // assign the local variables to the static final variables
    }
}
