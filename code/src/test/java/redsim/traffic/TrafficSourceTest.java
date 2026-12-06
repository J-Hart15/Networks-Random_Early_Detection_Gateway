package redsim.traffic;

import java.util.ArrayList;
import java.util.PriorityQueue;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import redsim.gateway.Gateway;
import redsim.queue.DropTailAlgorithm;
import redsim.sim.DiscreteEventSimulator;
import redsim.sim.Event;
import redsim.sim.SourceGetsNewPacketEvent;

public class TrafficSourceTest {

    @Test
    @DisplayName("Poisson traffic generation matches its configured packet rate")
    public void testPoissonGenerationRate() {
        // Expect 200 packets per second
        double packetsPerSecond = 200.0;
        double endTimestamp = 60000.0;

        // One bin is 1/10 second
        double binWidthMilliseconds = 1000;
        int binCount = (int) (endTimestamp / binWidthMilliseconds);

        // Initialize sim, gateway and sink
        DiscreteEventSimulator simulator = new DiscreteEventSimulator(endTimestamp, new PriorityQueue<Event>());
        simulator.setTestMode(); //Save past events to an array

        Gateway gateway = new Gateway(simulator, null, new DropTailAlgorithm(100), 100000000, 1.0);
        Sink sink = new Sink(simulator, gateway, 1.0);
        gateway.setSink(sink);

        // Initialize source with poisson traffic setting
        TrafficSource source = new TrafficSource("PoissonTestSource", simulator, gateway, 100000000, 1.0, 1);
        source.setSeed(42);
        source.poissonTraffic(packetsPerSecond, 1000);
        source.startTraffic(0.0);

        // Run the simulation to get events 
        simulator.StartSimulation();

        // Array where each element is number of packet generations per this bin
        int[] arrivalsPerBin = new int[binCount];
        ArrayList<Double> arrivalTimes = new ArrayList<>();

        // Get all SourceGetsNewPacketEvents, add them to the bin they belong to if they do not happen after the simulation ends
        for (Event event : simulator.getPastEvents()) {
            if (event instanceof SourceGetsNewPacketEvent) {
                double arrivalTime = event.GetActivationTime();

                if (arrivalTime < endTimestamp) {
                    arrivalTimes.add(arrivalTime);
                    int bin = (int) (arrivalTime / binWidthMilliseconds);

                    if (bin >= 0 && bin < binCount) {
                        arrivalsPerBin[bin]++;
                    }
                }
            }
        }
        double expectedArrivalsPerBin = packetsPerSecond * binWidthMilliseconds / 1000.0;
        
        for (int arrivals : arrivalsPerBin) {
            // System.out.println("Expected: " + expectedArrivalsPerBin + ". Observed: " + arrivals);
            assertTrue(Math.abs(arrivals - expectedArrivalsPerBin) <= (0.20 * expectedArrivalsPerBin),
        "Observed Arrivals Deviates from Expected arrivals more than 20%: Expected: " + expectedArrivalsPerBin + ". Observed: " + arrivals);
        }
    }

    @DisplayName("Pareto traffic generation matches its configured packet rate")
    public void testParetoGenerationRate() {
        // Expect 200 packets per second
        double packetsPerSecond = 200.0;
        double endTimestamp = 60000.0;

        // One bin is 1/10 second
        double binWidthMilliseconds = 1000;
        int binCount = (int) (endTimestamp / binWidthMilliseconds);

        // Initialize sim, gateway and sink
        DiscreteEventSimulator simulator = new DiscreteEventSimulator(endTimestamp, new PriorityQueue<Event>());
        simulator.setTestMode(); //Save past events to an array

        Gateway gateway = new Gateway(simulator, null, new DropTailAlgorithm(100), 100000000, 1.0);
        Sink sink = new Sink(simulator, gateway, 1.0);
        gateway.setSink(sink);

        // Initialize source with pareto traffic setting
        TrafficSource source = new TrafficSource("ParetoTestSource", simulator, gateway, 100000000, 1.0, 1);
        source.setSeed(42);
        source.paretoTraffic(1.5, packetsPerSecond, 1000);
        source.startTraffic(0.0);

        // Run the simulation to get events 
        simulator.StartSimulation();

        // Array where each element is number of packet generations per this bin
        int[] arrivalsPerBin = new int[binCount];
        ArrayList<Double> arrivalTimes = new ArrayList<>();

        // Get all SourceGetsNewPacketEvents, add them to the bin they belong to if they do not happen after the simulation ends
        for (Event event : simulator.getPastEvents()) {
            if (event instanceof SourceGetsNewPacketEvent) {
                double arrivalTime = event.GetActivationTime();

                if (arrivalTime < endTimestamp) {
                    arrivalTimes.add(arrivalTime);
                    int bin = (int) (arrivalTime / binWidthMilliseconds);

                    if (bin >= 0 && bin < binCount) {
                        arrivalsPerBin[bin]++;
                    }
                }
            }
        }
        double expectedArrivalsPerBin = packetsPerSecond * binWidthMilliseconds / 1000.0;
        
        for (int arrivals : arrivalsPerBin) {
            // System.out.println("Expected: " + expectedArrivalsPerBin + ". Observed: " + arrivals);
            assertTrue(Math.abs(arrivals - expectedArrivalsPerBin) <= (0.20 * expectedArrivalsPerBin),
        "Observed Arrivals Deviates from Expected arrivals more than 20%: Expected: " + expectedArrivalsPerBin + ". Observed: " + arrivals);
        }
    }

}