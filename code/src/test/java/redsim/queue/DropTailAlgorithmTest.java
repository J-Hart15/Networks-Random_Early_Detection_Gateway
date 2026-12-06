package redsim.queue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import redsim.packet.Packet;
import redsim.packet.Packet.PacketType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

public class DropTailAlgorithmTest {

    @Test
    @DisplayName("Drop Tail admits packets when the queue is empty")
    void admitsPacketsWhenQueueIsEmpty() {
        DropTailAlgorithm queue = new DropTailAlgorithm(20);

        for (int i = 0; i < 20; i++) {
            Packet packet = new Packet(null, null, 1, i, PacketType.DATA, 0);

            assertEquals(0, queue.queueSize());
            assertEquals(Queue.Decision.ADMIT, queue.onPacketArrival(packet, i));
            assertSame(packet, queue.popPacket(i));
            assertEquals(0, queue.queueSize());
        }
    }

    /*
        Also tests the transition between empty and full
    */
    @Test
    @DisplayName("Drop Tail rejects packets while the queue is full")
    void rejectsPacketsWhenQueueIsFull() {
        int capacity = 20;
        DropTailAlgorithm queue = new DropTailAlgorithm(capacity);
        Packet[] queuedPackets = new Packet[capacity];

        // Queue 20 packets to fill the queue to capacity
        // Save the packets to ensure they are popped in order
        for (int i = 0; i < capacity; i++) {
            queuedPackets[i] = new Packet(null, null, 1, i, PacketType.DATA, 0);
            assertEquals(Queue.Decision.ADMIT, queue.onPacketArrival(queuedPackets[i], i));
        }

        // Test that another 20 packets are refused due to the queue being full
        for (int i = 0; i < capacity; i++) {
            Packet rejectedPacket = new Packet(null, null, 1, i + capacity, PacketType.DATA, 0);

            assertEquals(Queue.Decision.BUFFER_FULL, queue.onPacketArrival(rejectedPacket, i + capacity));
            assertEquals(capacity, queue.queueSize());
        }

        // Test that the packets are popped in order of being admitted
        for (int i = 0; i < capacity; i++) {
            assertSame(queuedPackets[i], queue.popPacket(i + 2 * capacity));
        }

        // Verify that the queue is empty once the first 20 packets are dropped,
        // making sure that none of the refused packets were added accidentally
        assertEquals(0, queue.queueSize());
    }
}
