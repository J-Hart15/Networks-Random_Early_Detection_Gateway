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
    private int qFront, qBack; // indexes for front of queue and back of queue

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

    // Decision method
    public Decision onPacketArrival(Packet p) {
        if (this.qFront == increment(this.qBack)) {
            // the queue is full --> drop packet

            return Decision.DROP;
        } else {
            // the queue has room --> admit packet
            queue[this.qBack] = p;
            this.qBack = increment(this.qBack);

            return Decision.ADMIT;
        }
    }

    // pop a packet from the queue
    public Packet popPacket() {
        int index = this.qFront; // store index before incrementing
        this.qFront = increment(this.qFront);

        return queue[index];
    }
    
}
