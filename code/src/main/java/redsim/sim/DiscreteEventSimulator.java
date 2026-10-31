package redsim.sim;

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


    // Get current simulation time millisecond
    public int now() {
        return currentMillisecond;
    }
    
}
