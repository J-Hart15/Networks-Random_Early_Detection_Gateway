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
    private double currentMillisecond = 0.0;

    // The millisecond which is the last millisecond of the simulation. I.e. if this is 1589018941 then we simulate that ms and then quit
    private double endTimestamp;

    // This should naturally order the events by activationTime but needs to be tested
    private PriorityQueue<Event> eventQueue;
    private ArrayList<Event> pastEvents;

    /***
     * 
     * @param endTimestamp      End time of the simulation
     * @param startingEvents    Initial PriorityQueue of events that begins the event execution.
     *                          Should include an event for all sources sending their initial packet
     */
    public DiscreteEventSimulator(double endTimestamp, PriorityQueue<Event> startingEvents) {
        this.endTimestamp = endTimestamp;
        this.eventQueue = startingEvents;

        this.pastEvents = new ArrayList<Event>();
    }

    // Get current simulation time millisecond
    public double now() {
        return currentMillisecond;
    }

    // Need to actually learn how priority queue works
    public void ScheduleEvent(Event e) {
        eventQueue.add(e);
    }

    public void StartSimulation() {
        // Loop until we reach end of time
        while (currentMillisecond < endTimestamp) {
            // If there are no more events -> nothing creates new events -> sim is done
            if (eventQueue.size() == 0)
                break;

            // Get next event and set current time equal to 
            // the activation time of that event
            Event currentEvent = eventQueue.poll();
            currentMillisecond = currentEvent.GetActivationTime();
            pastEvents.add(currentEvent);

            //Activate the event's trigger
            currentEvent.OnActivated();
        }
    }

    public PriorityQueue<Event> GetQueue() {
        return this.eventQueue;
    }

    public void setQueue(PriorityQueue<Event> queue) {
        this.eventQueue = queue;
    }

    public ArrayList<Event> getPastEvents() {
        return pastEvents;
    }
}
