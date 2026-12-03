package redsim.packet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import redsim.gateway.Gateway;
import redsim.packet.Packet.PacketType;
import redsim.traffic.Sink;
import redsim.traffic.TrafficSource;


public class PacketTest {
    @BeforeEach 
    public void Init() {
    }

    @Test 
    @DisplayName("Testing Packet ACK Generation")
    public void testQueue() {
        System.out.println("Testing Packet ACK Generation");
        Gateway gateway = new Gateway(null, null, null, 0, 0);
        TrafficSource source = new TrafficSource("Source1", null, gateway, 0, 0, 0);
        Sink sink = new Sink(null, gateway, 0);
        gateway.setSink(sink);

        // Create 3 packets to advance the global packet ID so that the test packet has ID of 3
        new Packet(null, null, 0, 0, PacketType.DATA, 0);
        new Packet(null, null, 0, 0, PacketType.DATA, 0);
        new Packet(null, null, 0, 0, PacketType.DATA, 0);

        // Source sends this packet to gateway (using PacketArrivedEvent) with final destination of sink
        // The ACK for this packet should be from the Gateway to the Source with timestamp of when it would be activated and ACK ID of the first packet (0)
        Packet p = new Packet(source, sink, 100, 0.0, PacketType.DATA, 0);

        var ack = p.generateACKForThisPacket(gateway, source, 4.0);

        System.out.println(ack);

        assertEquals(gateway, ack.getSender());
        assertEquals(source, ack.getDestination());
        assertEquals(4.0, ack.getCreationTimestamp());
        assertEquals(3, ack.getReceivedPacketID());

        System.out.println();
    }
}