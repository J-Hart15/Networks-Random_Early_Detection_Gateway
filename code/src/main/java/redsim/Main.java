package redsim;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;

import redsim.config.ConfigFile;
import redsim.sim.DiscreteEventSimulator;
import redsim.stats.CsvTraceWriter;
import redsim.stats.FlowStats;

//Simulation entry point

public class Main
{
    public Main() 
    {
        
    }
    public static void main(String []args)
    {
        //1. Load configs
        String configPath = "configs/base.properties";
        List<String> cleanArgs = new ArrayList<>();
        for (String a : args) {
            if (a.startsWith("--config=")) configPath = a.substring("--config=".length());
            else cleanArgs.add(a);
        }
        ConfigFile cfg;
        try {
            cfg = new ConfigFile(configPath, cleanArgs.toArray(new String[0]));
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("error: " + e.getMessage());
            System.err.println("usage: java -jar redsim.jar [--config=path] [--key=value ...]");
            System.exit(1);
            return;
        }

        //2. Random Engine
        RandomGenerator REDRandom = new Random(cfg.seed);
        RandomGenerator [] sourceRandomGenerators = new RandomGenerator[cfg.sourceCount];
        for (int i = 0; i < sourceRandomGenerators.length; i++) {sourceRandomGenerators[i] = new Random(REDRandom.nextLong());
            
        }

        //3. Inialize sim

        DiscreteEventSimulator sim = new DiscreteEventSimulator(0, null);

        //4. Create output/ trace
        if (!Files.exists(Path.of(cfg.outputDir)))
        {
            try {
                Files.createDirectories(Path.of(cfg.outputDir));
            } catch (Exception e) {
                System.err.println("ERROR: Could not create output Directory for CSV file.");
                System.exit(1);
            }
        }

        CsvTraceWriter traceWriter = new CsvTraceWriter();
        FlowStats flowStatsWriter = new FlowStats();

        //5. Initalize Topology
        Queue queue;
        if (cfg.queueType.equalsIgnoreCase("DropTail")){
            queue = new DropTailAlgorithm(cfg.qBufferSize);
        } else {
            queue = new RedQueue(cfg.qBufferSize, RedAlgorithm(cfg.wq, cfg.minTh, cfg.maxTh, cfg.maxP, cfg.typicalTransmissionTime, REDRandom));
        } 

        Gateway gateway = new Gateway(sim);
        Sink sink = new Sink(sim, gateway, cfg.sinkGatewayPropDelay); //

        //gateway.setSink(sink); //Do we need the gateway to know where sink is 

        //6. Start Sources
        //Can Properties files do arrays for the diff source settings?
        //DO Sources need to use random gen?
        TrafficSource[] sourcesArray = new TrafficSource[cfg.sourceCount]; 
        for(int i = 0; i < cfg.sourceCount-1; i++){
            TrafficSource [i]src = new TrafficSource(sim, gateway, cfg.sourceChannelDataRateInbps[i], cfg.sourcePacketTravelTimeToGateway[i]); //for setting Need bits/bytes per second and prop delay
        }

        //7. Console output if demo

        //8. Run

        //9. Finish and exit

    }
}

/*main(args):
    # 1. Config: Main only splits off the path; ConfigFile does all validation
    configPath = "configs/base.properties"
    rest = []
    for a in args:
        if a starts with "--config=": configPath = text after "="
        else: rest.add(a)

    try:
        cfg = new ConfigFile(configPath, rest)
    catch IllegalArgumentException or IllegalStateException as e:
        print "error: " + e.message to stderr
        print usage line to stderr
        exit 1

    # 2. Randomness: Random objects passed around as RandomGenerator
    master  = new Random(cfg.seed)              # only used to make seeds
    redRng  = new Random(master.nextLong())     # always created first
    srcRngs = [new Random(master.nextLong()) for i in 0..cfg.sourceCount-1]
    # never draw from master again

    # 3. Engine
    sim = new DiscreteEventSimulator(cfg.durationMs, new PriorityQueue<Event>())

    # 4. Output
    create directory cfg.outDir
    trace = new TraceWriter(cfg.outDir + "/trace.csv")     # writes header row
    stats = new FlowStats(cfg.sourceCount)

    # 5. Topology
    if cfg.queueType == "RED":
        queue = new RedQueue(cfg.bufferSize,
                    new RedAlgorithm(cfg.wq, cfg.minTh, cfg.maxTh, cfg.maxP, typicalTxTime(cfg), redRng))
    else:
        queue = new DropTailAlgorithm(cfg.bufferSize)
    gateway = new Gateway(sim, queue, cfg.linkBps, trace, stats)
    sink    = new Sink(sim, gateway, cfg.sinkDelayMs)
    gateway.setSink(sink)                       # gateway and sink need each other

    # 6. Sources
    for i in 0..cfg.sourceCount-1:
        src = new TrafficSource(sim, gateway, cfg.source[i] settings, flowId = i, rng = srcRngs[i])
        sim.ScheduleEvent(src.firstArrivalEvent())

    # 7. Demo console output
    if cfg.progressEveryMs > 0:
        sim.ScheduleEvent(new ProgressEvent(cfg.progressEveryMs, sim, gateway, stats))   # reschedules itself

    # 8. Run
    print run header (queue type, seed, duration, RED parameters)
    sim.StartSimulation()

    # 9. Finish
    trace.close()
    stats.writeSummary(cfg.outDir + "/summary.csv", cfg.durationMs)   # per-flow rows plus Jain index
    print summary table
    exit 0


ConfigFile(path, overrides):
    p = load .properties at path            # unreadable -> IllegalStateException("Unable to load ... " + path)
    for o in overrides:
        must look like "--key=value" with a non-empty key and value, else IllegalArgumentException
        p[key] = value                      # command line wins over the file
    every key in p must be known (or start with "source."), else IllegalArgumentException("unknown config key")
    for each field: value = req(p, key)     # missing -> "missing config key: X"
                    parse it                # bad number -> "X is not a number: ..."
                    range check             # e.g. duration_ms > 0, wq in (0,1], minTh < maxTh,
                                            #      queue.type in {RED, DROPTAIL} */
