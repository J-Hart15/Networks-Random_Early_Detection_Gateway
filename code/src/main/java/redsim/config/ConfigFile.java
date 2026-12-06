package redsim.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

/**
 * @param wq                       queue weight for the EWMA, in (0, 1]
 * @param minTh                    minimum threshold for avg, in packets
 * @param maxTh                    maximum threshold for avg, in packets, greater than minTh
 * @param maxP                     maximum value of pb, in (0, 1]
 * @param typicalTransmissionTime  the transmission time of a typical packet, in ms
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
    public final RandomGenerator random;
    public final double typicalTransmissionTime;  // ms, derived: packetSizeBytes * 8 * 1000 / sinkGatewayDataRateInbps

    // Sink
    public final double sinkGatewayPropDelay;   // ms, ACK travel time from sink to gateway

    // TODO: init values for arrays
    // TrafficSource (index i = flow id)
    public final int[] sourceChannelDataRateInbps;       // constructor
    public final int[] sourcePacketTravelTimeToGateway;  // constructor, ms
    public final String[] sourceModel;                   // POISSON -> poissonTraffic, PARETO -> paretoTraffic

    //TODO: Some of these are set in the Traffic Source file, may need to call to this file.
    public final double[] sourcePacketsPerSecond;        // both traffic setters
    public final double[] sourceParetoAlpha;             // paretoTraffic only; 0 for Poisson
    public final int packetSizeBytes;                    // both traffic setters (also feeds typicalTransmissionTime)
    public final int maxWindow;                          // packets, receiver window cap on each source's congestion window

    // for main
    public final int sinkGatewayDataRateInbps;

    public ConfigFile(String configPath, String[] args) {
        // local variables to allow mutability while parsing args to overwrite the default config
        double wq = 0.0;
        double minTh = 0.0;
        double maxTh = 0.0;
        double maxP = 0.0;
        double typicalTransmissionTime = 0.0;
        RandomGenerator random;
        long seed = 42;
        int sourceCount = 2;
        String outputDir = "results";
        String traceFile = "trace.csv";
        String statsFile = "summary.csv";
        String queueType = "DropTailAlgorithm";
        int simDuration = 60;
        boolean demoRun = true;
        int qBufferSize = 100;
        double sinkGatewayPropDelay = 30.0;
        int packetSizeBytes = 8;
        int sinkGatewayDataRateInbps = 16;
        int maxWindow = 64;

        // get properties from file
        Properties loadProps = new Properties();
        try (FileInputStream inputFile = new FileInputStream(configPath)){
            loadProps.load(inputFile);

            wq = Double.parseDouble(loadProps.getProperty("wq"));
            minTh = Double.parseDouble(loadProps.getProperty("minTh"));
            maxTh = Double.parseDouble(loadProps.getProperty("maxTh"));
            maxP = Double.parseDouble(loadProps.getProperty("maxP"));
            seed = Long.parseLong(loadProps.getProperty("seed"));
            sourceCount = Integer.parseInt(loadProps.getProperty("sourceCount"));
            outputDir = loadProps.getProperty("outputDir");
            traceFile = loadProps.getProperty("traceFile");
            statsFile = loadProps.getProperty("statsFile");
            queueType = loadProps.getProperty("queueType");
            simDuration = Integer.parseInt(loadProps.getProperty("simDuration"));
            demoRun = Boolean.parseBoolean(loadProps.getProperty("demoRun"));
            qBufferSize = Integer.parseInt(loadProps.getProperty("qBufferSize"));
            sinkGatewayPropDelay = Double.parseDouble(loadProps.getProperty("sinkGatewayPropDelay"));
            sinkGatewayDataRateInbps = Integer.parseInt(loadProps.getProperty("sinkGatewayDataRateInbps"));
            packetSizeBytes = Integer.parseInt(loadProps.getProperty("packetSizeBytes"));
            maxWindow = Integer.parseInt(loadProps.getProperty("maxWindow", String.valueOf(maxWindow)));
            
        } catch (IOException e) {
            e.printStackTrace();
        }

        // overwrite with args
        if (args.length !=0) {
            for(String arg : args) {
                if (arg.startsWith("--wq=")) {
                    wq = Double.parseDouble(arg.substring(5));
                }
                if (arg.startsWith("--minTh=")) {
                    minTh = Double.parseDouble(arg.substring(8));
                }
                if (arg.startsWith("--maxTh=")) {
                    maxTh = Double.parseDouble(arg.substring(8));
                }
                if (arg.startsWith("--maxP=")) {
                    maxP = Double.parseDouble(arg.substring(7));
                }
                if (arg.startsWith("--seed=")) {
                    seed = Long.parseLong(arg.substring(7));
                }
                if (arg.startsWith("--sourceCount=")) {
                    sourceCount = Integer.parseInt(arg.substring(14));
                }
                if (arg.startsWith("--outputDir=")) {
                    outputDir = arg.substring(12);
                }
                if (arg.startsWith("--traceFile=")) {
                    traceFile = arg.substring(12);
                }
                if (arg.startsWith("--statsFile=")) {
                    statsFile = arg.substring(12);
                }
                if (arg.startsWith("--queueType=")) {
                    queueType = arg.substring(12);
                }
                if (arg.startsWith("--simDuration=")) {
                    simDuration = Integer.parseInt(arg.substring(14));
                }
                if (arg.startsWith("--demoRun=")) {
                    demoRun = Boolean.parseBoolean(arg.substring(10));
                }
                if (arg.startsWith("--qBufferSize=")) {
                    qBufferSize = Integer.parseInt(arg.substring(14));
                }
                if (arg.startsWith("--sinkGatewayPropDelay=")) {
                    sinkGatewayPropDelay = Double.parseDouble(arg.substring(23));
                }
                if (arg.startsWith("--sinkGatewayDataRateInbps=")) {
                    sinkGatewayDataRateInbps = Integer.parseInt(arg.substring(27));
                }
                if (arg.startsWith("--packetSizeBytes=")) {
                    packetSizeBytes = Integer.parseInt(arg.substring(18));
                }
                if (arg.startsWith("--maxWindow=")) {
                    maxWindow = Integer.parseInt(arg.substring(12));
                }
                // Per-source keys, e.g. --sourceModel.2=PARETO, go into the same Properties as the file
                if (arg.matches("--(sourceModel|sourceRate|paretoAlpha|sourceDelay)\\.\\d+=.*")) {
                    int eq = arg.indexOf('=');
                    loadProps.setProperty(arg.substring(2, eq), arg.substring(eq + 1));
                }
            }
        } 
        if (outputDir == null || outputDir.isBlank()) outputDir = "results";
        if (traceFile == null || traceFile.isBlank()) traceFile = "trace.csv";
        if (statsFile == null || statsFile.isBlank()) statsFile = "summary.csv";

        // make random
        random = RandomGeneratorFactory.of("L32X64MixRandom").create(seed);

        // assign the local variables to the static final variables
        this.wq = wq;
        this.minTh = minTh;
        this.maxTh = maxTh;
        this.maxP = maxP;
        this.typicalTransmissionTime = packetSizeBytes * 8.0 * 1000/ (double) sinkGatewayDataRateInbps;
        this.random = random;
        this.seed = seed;
        this.sourceCount = sourceCount;
        this.outputDir = outputDir;
        this.traceFile = traceFile;
        this.statsFile = statsFile;
        this.queueType = queueType;
        this.simDuration = simDuration;
        this.demoRun = demoRun;
        this.qBufferSize = qBufferSize;
        this.sinkGatewayPropDelay = sinkGatewayPropDelay;
        this.packetSizeBytes = packetSizeBytes;
        this.maxWindow = maxWindow;
        this.sinkGatewayDataRateInbps = sinkGatewayDataRateInbps; //TODO: add to prop file and args

        // Make the arrays
        int[] sourceDataRates = new int[this.sourceCount];
        int[] sourcePacketTimeGateway = new int[this.sourceCount];
        String[] sourceModelName = new String[this.sourceCount];
        double[] sourcePacketsPS = new double[this.sourceCount];
        double[] sourceParetoAlphaValue = new double[this.sourceCount];
        

        for (int i = 0; i< this.sourceCount; i++){
            String randomModel = this.random.nextBoolean() ? "POISSON" : "PARETO";
            double randomRate = 1_000.0 + this.random.nextInt(3_001);    // 1000-4000 pps
            double randomAlpha = 1.1 + 0.9 * this.random.nextDouble();   // 1.1-2.0
            int randomDelay = this.random.nextInt(8) + 1;   // 1-8 ms

            sourceDataRates[i] = 100_000_000;

            String delay = loadProps.getProperty("sourceDelay." + i);
            sourcePacketTimeGateway[i] = (delay != null && !delay.isBlank()) ? Integer.parseInt(delay.trim()) : randomDelay;

            String modelName = loadProps.getProperty("sourceModel." + i);
            sourceModelName[i] = ( modelName != null && !modelName.isBlank()) ? modelName.trim().toUpperCase() : randomModel;

            if (!sourceModelName[i].equals("POISSON") && !sourceModelName[i].equals("PARETO")){
                throw new IllegalArgumentException("sourceModel must be POISSON or PARETO: " + modelName);
            }

            String sourcePacketRate = loadProps.getProperty("sourceRate." + i);
            sourcePacketsPS[i] = ( sourcePacketRate != null && !sourcePacketRate.isBlank()) ? Double.parseDouble(sourcePacketRate) : randomRate;

            String pertoAVal = loadProps.getProperty("paretoAlpha." + i);
            sourceParetoAlphaValue[i] = !sourceModelName[i].equals("PARETO") ? 0 : (pertoAVal != null && !pertoAVal.isBlank()) ? Double.parseDouble(pertoAVal) : randomAlpha;   // 1.1-2.0

        }

        this.sourceChannelDataRateInbps = sourceDataRates;
        this.sourcePacketTravelTimeToGateway = sourcePacketTimeGateway;
        this.sourceModel = sourceModelName;
        this.sourcePacketsPerSecond = sourcePacketsPS;
        this.sourceParetoAlpha = sourceParetoAlphaValue;
    }
}
