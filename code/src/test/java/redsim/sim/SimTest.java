package redsim.sim;

import java.util.PriorityQueue;
import java.util.Random;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import redsim.gateway.Gateway;
import redsim.packet.Packet;
import redsim.packet.Packet.PacketType;
import redsim.queue.DropTailAlgorithm;
import redsim.traffic.Sink;
import redsim.traffic.TrafficSource;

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
    @DisplayName("Single Event Activation Time Test")
    public void testActvationTime() {
        // System.out.println("Single Event Activation Time Test");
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
        sim.setTestMode();

        Gateway gateway = new Gateway(sim, null, queue, gatewaySinkDataRateInbps, gatewaySinkPacketTravelTime);
        Sink sink = new Sink(sim, gateway, gatewaySinkPacketTravelTime);
        gateway.setSink(sink);

        TrafficSource source1 = new TrafficSource("Source1", sim, gateway, sourceChannelDataRateInbps, (int) sourcePacketTravelTimeToGateway, 1);
        source1.setSeed(master.nextLong());
        source1.setDestiniation(sink);

        double expected_execution_time = 32.62;
        sim.GetQueue().add(new SourceGetsNewPacketEvent(expected_execution_time, null, null));

        // This WILL error but all we care about is that the
        try {
            sim.StartSimulation();
        } 
        catch (Exception e) {

        }

        double actualActivationTime = sim.getPastEvents().get(0).GetActivationTime();

        assertEquals(expected_execution_time, actualActivationTime, "Assertion for expected activation time = actual activation time");
    }

    @Test 
    @DisplayName("Full Source to Sink Event Simulation Test")
    public void testScheduling1() {
        System.out.println("Source-Sink Simulation Test");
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
        sim.setTestMode();

        Gateway gateway = new Gateway(sim, null, queue, gatewaySinkDataRateInbps, gatewaySinkPacketTravelTime);
        Sink sink = new Sink(sim, gateway, gatewaySinkPacketTravelTime);
        gateway.setSink(sink);

        TrafficSource source1 = new TrafficSource("Source1", sim, gateway, sourceChannelDataRateInbps, sourcePacketTravelTimeToGateway, 1);
        source1.setSeed(master.nextLong());
        source1.setDestiniation(sink);

        sim.GetQueue().add(new SourceGetsNewPacketEvent(0.0, new Packet(source1, sink, 1000, 0.0, PacketType.DATA, 0), source1));

        sim.StartSimulation();

        System.out.println("Past Queue");
        for (int i = 0; i < sim.getPastEvents().size(); i++) {
            System.out.println(i + 1 + ": " + sim.getPastEvents().get(i).toString());
        }

        System.out.println("Current Queue");
        for (int i = 0; i < sim.GetQueue().size(); i++) {
            System.out.println(i + 1 + ": " + sim.GetQueue().poll().toString());
        }
        // Dummy
        // assertEquals(true, true);

        var pastEvents = sim.getPastEvents();

        double[] correctActivationTimes = new double[] {
            0.0,                // Start at 0
            0.08,               // 0.08 ms to download 1000 byte to 100 Mbps link
            4.08,               // 4 ms for prop delay source-gateway
            4.257777777777778,  // ((1000 byte * 8 bits/byte ) * 1000 seconds ) / 45e6 bps = 0.177777777778 milliseconds download 
            6.257777777777778,  // 2 ms for prop delay gateway-sink
            8.257777777777779,  // 2 ms for prop delay sink-gateway (ACK)
            12.257777777777779, // 4 ms for prop delay gateway-source (gateway forwards the sink's ACK)
            1000.0              // 1000 ms = 1 second ACK timeout from TCP
        };

        assertEquals(correctActivationTimes.length, pastEvents.size());

        for (int i = 0; i < correctActivationTimes.length; i++) {
            assertEquals(correctActivationTimes[i], pastEvents.get(i).GetActivationTime(),  1e-8);
        }

        assertTrue(pastEvents.get(0) instanceof SourceGetsNewPacketEvent);
        assertTrue(pastEvents.get(1) instanceof TransmissionCompleteEvent);
        assertTrue(pastEvents.get(2) instanceof PacketArrivedEvent);
        assertTrue(pastEvents.get(3) instanceof TransmissionCompleteEvent);
        assertTrue(pastEvents.get(4) instanceof PacketArrivedEvent);
        assertTrue(pastEvents.get(5) instanceof PacketArrivedEvent);
        assertTrue(pastEvents.get(6) instanceof PacketArrivedEvent);
        assertTrue(pastEvents.get(7) instanceof AckTimeoutEvent);

        var event1 = (SourceGetsNewPacketEvent) pastEvents.get(0);
        TransmissionCompleteEvent event2 = (TransmissionCompleteEvent) pastEvents.get(1);
        PacketArrivedEvent event3 = (PacketArrivedEvent) pastEvents.get(2);
        TransmissionCompleteEvent event4 = (TransmissionCompleteEvent) pastEvents.get(3);
        PacketArrivedEvent event5 = (PacketArrivedEvent) pastEvents.get(4);
        PacketArrivedEvent event6 = (PacketArrivedEvent) pastEvents.get(5);
        PacketArrivedEvent event7 = (PacketArrivedEvent) pastEvents.get(6);
        AckTimeoutEvent event8 = (AckTimeoutEvent) pastEvents.get(7);

        assertEquals(source1, event1.getSource());

        assertEquals(source1, event2.getSender());
        assertEquals(gateway, event2.getDestination());

        assertEquals(PacketType.DATA, event3.getPacket().getPacketType());
        assertEquals(gateway, event3.getRecipientOfPacket());
        
        assertEquals(gateway, event4.getSender());
        assertEquals(sink, event4.getDestination());

        assertEquals(PacketType.DATA, event5.getPacket().getPacketType());
        assertEquals(sink, event5.getRecipientOfPacket());

        assertEquals(PacketType.ACK, event6.getPacket().getPacketType());
        assertEquals(gateway, event6.getRecipientOfPacket());

        assertEquals(PacketType.ACK, event7.getPacket().getPacketType());
        assertEquals(source1, event7.getRecipientOfPacket());

        assertEquals(0, event8.getPacketId());
        assertEquals(source1, event8.getDevice());


        System.out.println();
    }
}
