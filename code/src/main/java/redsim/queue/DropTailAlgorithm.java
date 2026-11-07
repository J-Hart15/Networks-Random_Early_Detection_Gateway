package redsim.queue;

import redsim.packet.Packet;

public final class DropTailAlgorithm {

    public enum Decision {
        // admit or drop incoming packet
        ADMIT,
        DROP
    }

    /* Fields */
    private final Packet[] queue;
    private int qFront, qBack; // indexes for froont of queue and back of queue

    /* Methods */
    // Constructor
    public DropTailAlgorithm(int qSize) {
        this.queue = new Packet[qSize]; // create queue
        this.qFront = 0;
        this.qBack = 0;
    }

    // helper method for incrementing index w/ wraparound
    private int increment(int i) {
        return (i + 1) % queue.length;
    }
    
}
