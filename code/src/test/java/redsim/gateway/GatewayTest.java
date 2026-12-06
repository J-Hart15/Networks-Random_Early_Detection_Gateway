package redsim.gateway;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import redsim.packet.Packet;
import redsim.packet.Packet.PacketType;
import redsim.queue.Queue;
import redsim.sim.DiscreteEventSimulator;
import redsim.sim.Event;
import redsim.traffic.Sink;
import redsim.traffic.TrafficSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GatewayTest {

    @Test
    @DisplayName("Gateway pops admitted packets in arrival order")
    void popsPacketsInArrivalOrder() {
        // Initialize simulator, gateway, sink, source
        // Use the recording queue from below that records packets as they are popped for comparison later
        DiscreteEventSimulator simulator = new DiscreteEventSimulator(100, new PriorityQueue<Event>());

        RecordingQueue queue = new RecordingQueue(3);
        Gateway gateway = new Gateway(simulator, null, queue, 1_000_000, 0);

        Sink sink = new Sink(simulator, gateway, 0);
        gateway.setSink(sink);

        TrafficSource source = new TrafficSource("Source", simulator, gateway, 1_000_000, 0, 1);

        // Create 3 packets and add them to the Gateway
        Packet first = new Packet(source, sink, 1, 0, PacketType.DATA, 0);
        Packet second = new Packet(source, sink, 1, 1, PacketType.DATA, 0);
        Packet third = new Packet(source, sink, 1, 2, PacketType.DATA, 0);

        gateway.ReceivePacket(first);
        gateway.ReceivePacket(second);
        gateway.ReceivePacket(third);

        // First packet is sent immediately. Second and third packets are sent after first and second are done transmitting
        gateway.OnTransmissionComplete(first.getID());
        gateway.OnTransmissionComplete(second.getID());

        assertEquals(List.of(first, second, third), queue.poppedPackets);
    }

    // Reimplementation of DropTailAlgorithm that just adds the packets to a list as they are popped
    // for recording purposes
    private class RecordingQueue extends Queue {
        private final List<Packet> poppedPackets = new ArrayList<>();

        RecordingQueue(int capacity) {
            super(capacity);
        }

        @Override
        public Decision onPacketArrival(Packet packet, double time) {
            return pushPacket(packet) ? Decision.ADMIT : Decision.BUFFER_FULL;
        }

        @Override
        public Packet popPacket(double time) {
            Packet packet = super.popPacket(time);
            if (packet != null) {
                poppedPackets.add(packet);
            }
            return packet;
        }
    }
}
