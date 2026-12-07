package redsim;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

import redsim.config.ConfigFile;
import redsim.gateway.Gateway;
import redsim.queue.*;
import redsim.sim.*;
import redsim.stats.*;
import redsim.traffic.*;

// Simulation entry point
public class Main {
    public static void main(String[] args) {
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

        //2. Random engine: master only hands out seeds, always in this order
        Random master = new Random(cfg.seed);
        Random redRandom = new Random(master.nextLong());
        long[] sourceSeeds = new long[cfg.sourceCount];
        for (int i = 0; i < cfg.sourceCount; i++) sourceSeeds[i] = master.nextLong();

        //3. Initialize sim (starts empty; sources schedule their own first events)
        DiscreteEventSimulator sim = new DiscreteEventSimulator(cfg.simDuration, new PriorityQueue<>());

        //4. Output
        Path outDir = Path.of(cfg.outputDir);
        try {
            Files.createDirectories(outDir);
        } catch (IOException e) {
            System.err.println("error: could not create output directory " + outDir + ": " + e.getMessage());
            System.exit(1);
            return;
        }

        try (CsvTraceWriter trace = new CsvTraceWriter(outDir.resolve(cfg.traceFile))) {
            FlowStats stats = new FlowStats(cfg.sourceCount, outDir.resolve(cfg.statsFile));

            //5. Topology
            Queue queue = cfg.queueType.equalsIgnoreCase("DropTailAlgorithm")
                    ? new DropTailAlgorithm(cfg.qBufferSize)
                    : new RedAlgorithm(cfg.qBufferSize, cfg.wq, cfg.minTh, cfg.maxTh, cfg.maxP,
                                            cfg.typicalTransmissionTime, redRandom);
                                            
            //TODO: add trace, stats at Gateway
            Gateway gateway = new Gateway(sim, null, queue, cfg.sinkGatewayDataRateInbps, cfg.sinkGatewayPropDelay);
            Sink sink = new Sink(sim, gateway, cfg.sinkGatewayPropDelay);

            //We have to have Gateway have a null sink initially because Gateway needs to exist for Sink to be made too
            gateway.setSink(sink);
            gateway.setTrace(trace);
            gateway.setStats(stats);

            //6. Sources
            TrafficSource[] sources = new TrafficSource[cfg.sourceCount];
            for (int i = 0; i < cfg.sourceCount; i++) {
                TrafficSource source = new TrafficSource("Source" + i, sim, gateway, cfg.sourceChannelDataRateInbps[i],
                    cfg.sourcePacketTravelTimeToGateway[i], i);

                source.setTrace(trace);
                source.setSeed(sourceSeeds[i]);
                source.setMaxWindow(cfg.maxWindow);
                source.setDestiniation(sink);
                if (cfg.sourceModel[i].equalsIgnoreCase("PARETO"))
                    source.paretoTraffic(cfg.sourceParetoAlpha[i], cfg.sourcePacketsPerSecond[i], cfg.packetSizeBytes);
                else
                    source.poissonTraffic(cfg.sourcePacketsPerSecond[i], cfg.packetSizeBytes);
                source.startTraffic(0);
                sources[i] = source;
            }

            //7. Run
            System.out.printf("queue=%s seed=%d duration=%dms%n", cfg.queueType, cfg.seed, cfg.simDuration);
            sim.StartSimulation();

            //8. Finish
            stats.writeSummary(sources, cfg.simDuration);
            stats.printSummary(sources, cfg.simDuration);
            CsvTraceWriter.writeCwnd(outDir.resolve("congestion_window.csv"), sources);
        } catch (IOException e) {
            System.err.println("error: writing results failed: " + e.getMessage());
            System.exit(1);
        }

        try {
            new PlotTrace(outDir.resolve(cfg.traceFile), cfg.queueType)
                    .createPlots(outDir.resolve("queue.png"), 0, cfg.simDuration, cfg.qBufferSize);
            PlotTrace.createCwndPlot(outDir.resolve("congestion_window.csv"), outDir.resolve("congestion_window.png"),
                    cfg.queueType + ": congestion window per flow", 0, cfg.simDuration, cfg.maxWindow);
        } catch (IOException e) {
            System.err.println("warning: plotting failed: " + e.getMessage());
        }


        //9. Demo: replay the finished trace (after try-with-resources has closed and flushed it)
        if (cfg.demoRun) CsvTraceWriter.replay(outDir.resolve(cfg.traceFile), cfg.simDuration);
    }
}
