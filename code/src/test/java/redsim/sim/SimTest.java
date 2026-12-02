package redsim.sim;

import redsim.gateway.Gateway;
import redsim.traffic.*;
import redsim.packet.*;
import redsim.packet.Packet.PacketType;
import redsim.queue.DropTailAlgorithm;
import redsim.traffic.TrafficSource;
import redsim.sim.*;

import java.util.PriorityQueue;
import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import redsim.stats.CsvTraceWriter;

public class SimTest {

    private DiscreteEventSimulator simulator;

    @BeforeEach 
    public void Init() {
        simulator = new DiscreteEventSimulator(500000, new PriorityQueue<Event>());
        simulator.ScheduleEvent(new AckTimeoutEvent(10, null));
        simulator.ScheduleEvent(new SourceGetsNewPacketEvent(9, null, null));
        simulator.ScheduleEvent(new TransmissionCompleteEvent(13, null, null, simulator));
    }

    @Test 
    @DisplayName("Testing EventQueue Polling")
    public void testQueue() {
        // var queue = simulator.GetQueue();
        
        // int[] times = new int[queue.size()];

        // for (int i = 0; i < queue.size(); i++ ) {
        //     times[i] = queue.poll().GetActivationTime();
        // }

        // for (int i : times) {
        //     System.out.print(i + ",");
        // }
        // System.out.println();


        Assertions.assertEquals(9, simulator.GetQueue().peek().GetActivationTime());
        System.out.println("First assertion done");
        Assertions.assertEquals(simulator.GetQueue().poll().GetActivationTime(), 9);
        System.out.println("Second assertion done");

        Assertions.assertEquals(simulator.GetQueue().poll().GetActivationTime(), 10);
        Assertions.assertEquals(simulator.GetQueue().poll().GetActivationTime(), 13);
        Assertions.assertEquals(simulator.GetQueue().poll(), null);
    }

    @Test 
    @DisplayName("Testing Event Queue All Values Ordering")
    public void testQueue2() {
        
        System.out.println("Queue size: " + simulator.GetQueue().size());

        double[] results = new double[3];

        for (int i = 0; i < 3; i++) {
            results[i] = simulator.GetQueue().poll().GetActivationTime();
        }

        Assertions.assertAll("Items", 
            () -> assertEquals(9, results[0]),
            () -> assertEquals(10, results[1]),
            () -> assertEquals(13, results[2])
        );
    }

    @Test 
    @DisplayName("Event Scheduler Test 1")
    public void testScheduling1() {
        System.out.println("TestScheduling1");
        int randomSeed = 42;
        double endTimeStamp = 2000.0;
        int queueSize = 20; // Example size

        // All numbers gotten from paper figure 4 for simplicity
        int gatewaySinkDataRateInbps = 45000000; // 45 Mbps
        int gatewaySinkPacketTravelTime = 2; // 2 ms

        int sourceChannelDataRateInbps = 100000000; // 100 Mbps
        double sourcePacketTravelTimeToGateway = 4.0; // 4ms (use source 2 time)

        Random master = new Random(randomSeed);
        DropTailAlgorithm queue = new DropTailAlgorithm(queueSize);
        DiscreteEventSimulator sim = new DiscreteEventSimulator(endTimeStamp, new PriorityQueue<Event>());

        Gateway gateway = new Gateway(sim, null, queue, gatewaySinkDataRateInbps, gatewaySinkPacketTravelTime);
        Sink sink = new Sink(sim, gateway, gatewaySinkPacketTravelTime);
        gateway.setSink(sink);

        TrafficSource source1 = new TrafficSource("Source1", sim, gateway, sourceChannelDataRateInbps, sourcePacketTravelTimeToGateway, 0);
        source1.setSeed(master.nextLong());
        source1.setDestiniation(sink);

        sim.GetQueue().add(new SourceGetsNewPacketEvent(0.0, new Packet(source1, sink, 1000, 0.0, PacketType.DATA, 0), source1));

        sim.StartSimulation();

        System.out.println("Past Queue");
        for (Event e : sim.getPastEvents()) {
            System.out.println(e.toString());
        }

        System.out.println("Current Queue");
        for (Event e : sim.GetQueue()) {
            System.out.println(e.toString());
        }

        // Dummy
        assertEquals(true, true);
    }
}
