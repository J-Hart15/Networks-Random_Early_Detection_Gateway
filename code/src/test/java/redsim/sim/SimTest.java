package redsim.sim;

import redsim.packet.*;

import java.util.PriorityQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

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
}
