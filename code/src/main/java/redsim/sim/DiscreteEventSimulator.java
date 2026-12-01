package redsim.sim;

import java.util.PriorityQueue;
import java.util.ArrayList;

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

    // The millisecond which is the last millisecond of the simulation. I.e. if this is 1589018941 then we simulate that ms and then quit
    private int endTimestamp;

    // This should naturally order the events by activationTime but needs to be tested
    private PriorityQueue<Event> eventQueue;
    private ArrayList<Event> pastEvents;

    /***
     * 
     * @param endTimestamp      End time of the simulation
     * @param startingEvents    Initial PriorityQueue of events that begins the event execution.
     *                          Should include an event for all sources sending their initial packet
     */
    public DiscreteEventSimulator(int endTimestamp, PriorityQueue<Event> startingEvents) {
        this.endTimestamp = endTimestamp;
        this.eventQueue = startingEvents;

        this.pastEvents = new ArrayList<Event>();
    }

    // Get current simulation time millisecond
    public int now() {
        return currentMillisecond;
    }

    // Need to actually learn how priority queue works
    public void ScheduleEvent(Event e) {
        eventQueue.add(e);
    }

    public void StartSimulation() {
       //This could probably break since if there are no events -> then no events will ever be added by another event
        while (currentMillisecond < endTimestamp) {
            if (eventQueue.size() == 0)
                continue;

            while (eventQueue.peek().GetActivationTime() == currentMillisecond) {
                Event currentEvent = eventQueue.poll();
                pastEvents.add(currentEvent);
                currentEvent.OnActivated();
            }

            currentMillisecond += 1;
        }
    }

    public PriorityQueue<Event> GetQueue() {
        return this.eventQueue;
    }
}
