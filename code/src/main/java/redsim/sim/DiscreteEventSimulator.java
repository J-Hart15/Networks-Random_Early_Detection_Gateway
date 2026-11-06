package redsim.sim;

import java.util.PriorityQueue;

/*
From README.md:

The discrete event engine: 
    the event base class,
    the scheduler (a priority queue ordered by simulated time),
    and the seeded random number generators. 
    
    No networking logic goes here.

*/

public class DiscreteEventSimulator {

    // Milliseconds since simulation time began
    private int currentMillisecond = 0;

    private PriorityQueue<Event> eventQueue;

    public DiscreteEventSimulator() {

    }

    // Get current simulation time millisecond
    public int now() {
        return currentMillisecond;
    }

    // Need to actually learn how priority queue works
    public void ScheduleEvent(Event e) {
        eventQueue.add(e);
    }
}
