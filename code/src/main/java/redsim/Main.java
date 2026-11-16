package redsim;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;


public class Main
{
    public Main() 
    {
        
    }
    

    public static void main(String []args)
    {
        //1. Load configs
        Properties props = new Properties();

        //Default read from config file  
        //Config file needs to ba .properties file
        String configPath = "config/ConfigFile.properties";

        //1.a
        for (String cliArgs : args){
            if (cliArgs.startsWith("--config_path=")){
                configPath = cliArgs.substring("--config_path=".length());
            }
        }
        // 1.b
        try (Reader reader = Files.newBufferedReader(Path.of(configPath), StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load configuration file " + configPath, e);
        }
        //1.c
        for (String cliArgs : args){
            if (!cliArgs.startsWith("--") || !cliArgs.contains("=") || !cliArgs.startsWith("--config_path=")) continue;

            String keyVal [] = cliArgs.substring(2).split("=",2);
            props.setProperty(keyVal[0], keyVal[1]);
        }
        
        //2. Random Engine

        //3. Inialize sim

        //4. Create output/ trace

        //5. Initalize Topology

        //6. Start Sources

        //7. Console output if demo

        //8. Run

        //9. Finish and exit

    }
}

/* main(args):
    # 1. Config
    configPath = value of "--config" in args, else "configs/base.properties"
    props = load properties file at configPath
    for each arg of the form "--key=value" except --config:
        props[key] = value                       # command line wins over file
    cfg = Config.from(props)                     # parse + validate; throw with a clear message on bad/missing keys
        # seed, duration_ms, queue.type, buffer.size, link.bps,
        # red.wq/minth/maxth/maxp, source.N.*, sink.delay_ms, out.dir, progress.every_ms

    # 2. Randomness (one master seed -> one stream per component, created in a fixed order)
    master   = new Random(cfg.seed)
    redRng   = new Random(master.nextLong())
    srcRngs  = [new Random(master.nextLong()) for each source in cfg.sources]

    # 3. Engine
    sim = new DiscreteEventSimulator(cfg.durationMs, new PriorityQueue<Event>())

    # 4. Output
    create directory cfg.outDir
    trace = new TraceWriter(cfg.outDir + "/trace.csv")      # writes the header row
    stats = new FlowStats(number of sources)

    # 5. Topology: gateway <-> sink depend on each other, so build the gateway first and attach the sink after
    queue = if cfg.queueType == RED:
                new RedQueue(cfg.bufferSize, new RedAlgorithm(cfg.wq, cfg.minTh, cfg.maxTh, cfg.maxP,
                                                              typicalTxTime(cfg), redRng))
            else:
                new DropTailAlgorithm(cfg.bufferSize)
    gateway = new Gateway(sim, queue, cfg.linkBps, trace, stats)
    sink    = new Sink(sim, gateway, cfg.sinkDelayMs)
    gateway.setSink(sink)

    # 6. Sources, each scheduling its first packet
    for i, s in cfg.sources:
        src = new TrafficSource(sim, gateway, s.channelBps, s.delayMs,
                                flowId = i, dist = s.dist, rate = s.rate, rng = srcRngs[i])
        sim.ScheduleEvent(src.firstArrivalEvent())     # SourceGetsNewPacketEvent at t = first interarrival time

    # 7. Live console output for the demo
    if cfg.progressEveryMs > 0:
        sim.ScheduleEvent(new ProgressEvent(cfg.progressEveryMs, sim, gateway, stats))
            # prints "t=..  q=..  avg=..  drops=.." then schedules itself again

    # 8. Run
    print one-line run header (queue type, seed, duration, RED parameters)
    sim.StartSimulation()

    # 9. Finish
    trace.close()
    stats.writeSummary(cfg.outDir + "/summary.csv", cfg.durationMs)   # per-flow rows plus a total row with the Jain index
    print summary table to console
    exit 0

on error loading or validating the config:
    print message + usage line to stderr, exit 1 */
