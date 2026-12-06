package redsim.queue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import redsim.packet.Packet;
import redsim.packet.Packet.PacketType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RedAlgorithmTest {

    @Test
    @DisplayName("RED average decays exponentially while the queue is empty")
    void testREDAverageQueueExponentialDecay() {
        // Initialize RED Algorithm with average queue size 4, queue weight wq=0.25, typical transmission time 5.0
        RedAlgorithm queue = new RedAlgorithm(4, 0.25, 100, 200, 0.1, 5, new Random(0));
        Packet first = new Packet(null, null, 1, 0, PacketType.DATA, 0);
        Packet second = new Packet(null, null, 1, 0, PacketType.DATA, 0);

        // Queue admits the packets
        assertEquals(Queue.Decision.ADMIT, queue.onPacketArrival(first, 0));
        assertEquals(Queue.Decision.ADMIT, queue.onPacketArrival(second, 1));
        // Average queue size 0.25
        assertEquals(0.25, queue.average(), 1e-12);

        // Pop the packets to begin the idle time at time 3
        assertSame(first, queue.popPacket(2));
        assertSame(second, queue.popPacket(3));
        assertEquals(3, queue.idleStartTime(), 1e-12);

        // Queue gets new packet at time 13
        /*
        Thus,   
            m = (current_time - idle_start_time) / (typical packet transmission time)
              = (13 - 3) / (5.0)

            avg <- avg * (1 - w_q)^m
                = 0.25 * (1 - 0.25) ^ ((13 - 3) / (5.0))
        */
        Packet afterIdle = new Packet(null, null, 1, 13, PacketType.DATA, 0);
        assertEquals(Queue.Decision.ADMIT, queue.onPacketArrival(afterIdle, 13));
        assertEquals(0.25 * Math.pow(1 - 0.25, (13 - 3) / 5.0), queue.average(), 1e-12);
    }

    @Test
    @DisplayName("RED admits packets while the average is below the initial drop threshold")
    void testREDUnderMinThreshold() {
        // The minimum threshold is 20. 
        // If we add all 20 packets, the average queue size never goes over 20 so no packet is dropped
        // 20 Was chosen to increase chance that a bad calculation triggers the probability of dropping the packet as true
        double minThreshold = 20;
        RedAlgorithm queue = new RedAlgorithm(30, 1, minThreshold, 40, 0.5, 5, new Random(0));

        // Add 20 packets
        for (int i = 0; i < 20; i++) {
            Packet packet = new Packet(null, null, 1, i, PacketType.DATA, 0);

            assertEquals(Queue.Decision.ADMIT, queue.onPacketArrival(packet, i));
            assertTrue(queue.average() < minThreshold);
        }

        // Check that all packets are added and the probabilities are 0
        assertEquals(20, queue.queueSize());
        assertEquals(0, queue.lastInitialProbability());
        assertEquals(0, queue.lastDropProbability());
        // -1 when average is below the minimum threshold
        assertEquals(-1, queue.count());
    }

    @Test
    @DisplayName("RED initial drop probability increases linearly toward the upper threshold")
    void testREDDropProbabilityScalesLinearly() {
        double minThreshold = 2;
        double maxThreshold = 10;
        RedAlgorithm queue = new RedAlgorithm(20, 1, minThreshold, maxThreshold, 0.4, 5, new Random(0));

        // As the queue size approaches the max threshold, the drop probability increases linearly,
        // meaning the difference between queue sizes should be linear too
        int[] queueSizes = {3, 5, 7, 9};
        double[] expectedProbabilities = {0.05, 0.15, 0.25, 0.35};
        double[] probabilities = new double[queueSizes.length];

        // For each queue size, have the queue decide what to do for the packet, save the drop probability,
        // and assert this is equal to the expected one 
        for (int i = 0; i < queueSizes.length; i++) {
            queue.decide(queueSizes[i], i);
            probabilities[i] = queue.lastInitialProbability();
            assertEquals(expectedProbabilities[i], probabilities[i], 1e-12);
        }

        // Check that the difference between probabilities is linear -> same change for same queue size difference
        assertEquals(0.1, probabilities[1] - probabilities[0], 1e-12);
        assertEquals(0.1, probabilities[2] - probabilities[1], 1e-12);
        assertEquals(0.1, probabilities[3] - probabilities[2], 1e-12);
    }

    @Test
    @DisplayName("RED drops every packet when the average exceeds the upper threshold")
    void testREDForcesDropsAboveMaxThreshold() {
        double maxThreshold = 1;
        RedAlgorithm queue = new RedAlgorithm(5, 0.5, 0.25, maxThreshold, 0.5, 5, new Random(0));

        // Admit 2 packets in a period of 1 ms so average is above the max threshold
        // Seed deteriminism ensures the queue adds both packets in this test, whereas different seeds might result in failure due to random chance
        assertEquals(Queue.Decision.ADMIT,
                queue.onPacketArrival(new Packet(null, null, 1, 0, PacketType.DATA, 0), 0));
        assertEquals(Queue.Decision.ADMIT,
                queue.onPacketArrival(new Packet(null, null, 1, 1, PacketType.DATA, 0), 1));

        // Add several more packets and assert that the probability of dropping is 100% and the packet was not added
        for (int i = 2; i < 5; i++) {
            Packet packet = new Packet(null, null, 1, i, PacketType.DATA, 0);

            assertEquals(Queue.Decision.FORCED_DROP, queue.onPacketArrival(packet, i));
            assertTrue(queue.average() > maxThreshold);
            assertEquals(1, queue.lastDropProbability());
            assertEquals(2, queue.queueSize());
        }
    }

    @Test
    @DisplayName("RED decisions transition at the minimum and maximum thresholds")
    void testREDThresholdBoundaryTransitions() {
        double minThreshold = 2;
        double maxThreshold = 4;
        RedAlgorithm queue = new RedAlgorithm(5, 1, minThreshold, maxThreshold, 0.1, 5, new Random(0));

        // At size of 0, the probability of dropping is 0
        assertEquals(Queue.Decision.ADMIT, queue.decide(1, 0));
        assertEquals(0, queue.lastInitialProbability());
        assertEquals(-1, queue.count());
        System.out.println(queue.average());

        // average queue size is 2 which is equal to minThreshold so probability is 0
        assertEquals(Queue.Decision.ADMIT, queue.decide(2, 1));
        assertEquals(0, queue.lastInitialProbability());
        assertEquals(0, queue.count());
        System.out.println(queue.average());

        // Average queue size is 3 so probability is 0.05 (p_b = (0.1) * ((3-2)/(4-2)) = (0.1)(1/2) = 0.05)
        assertEquals(Queue.Decision.ADMIT, queue.decide(3, 2));
        assertEquals(0.05, queue.lastInitialProbability(), 1e-12);
        assertEquals(1, queue.count());
        System.out.println(queue.average());

        // Average queue size is 4 = max threshold so probability is 1 because we now drop all
        assertEquals(Queue.Decision.FORCED_DROP, queue.decide(4, 3));
        assertEquals(1, queue.lastInitialProbability());
        assertEquals(1, queue.lastDropProbability());
        assertEquals(0, queue.count());
        System.out.println(queue.average());
    }

    @Test
    @DisplayName("RED moving average smooths a change in queue size")
    void testREDMovingAverageInputSmoothing() {
        double wq = 0.25;
        int[] queueSizes = {0, 1, 2, 3, 4};
        RedAlgorithm queue = new RedAlgorithm(10, wq, 10, 20, 0.5, 5, new Random(0));

        // Verify that each packet addition results in an average that is less than the actual queue size at that time
        for (int i = 0; i < queueSizes.length; i++) {
            assertEquals(Queue.Decision.ADMIT, queue.decide(queueSizes[i], i));

            // Print for visual confirmation
            System.out.println(queue.average()); 

            if (i > 0) {
                assertTrue(queue.average() < queueSizes[i]);
            }
        }
    }
}
