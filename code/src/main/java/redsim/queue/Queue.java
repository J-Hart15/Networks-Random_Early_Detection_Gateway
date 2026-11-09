package redsim.queue;

import redsim.packet.Packet;

public class Queue {

    /* Fields */
    protected final Packet[] queue;
    protected int qFront, qBack; // indexes for front of queue and back of queue

    public enum Decision {
        // admit or drop incoming packet
        ADMIT,
        DROP
    }

    // Constructor
    public Queue(int qSize) {
        this.queue = new Packet[qSize]; // create queue
        this.qFront = 0;
        this.qBack = 0;
    }

    // helper method for incrementing index w/ wraparound
    protected int increment(int i) {

        return (i + 1) % queue.length;
    }
}
