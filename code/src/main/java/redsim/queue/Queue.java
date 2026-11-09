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

    // pop a packet from the queue
    public Packet popPacket() {
        int index = this.qFront; // store index before incrementing
        this.qFront = increment(this.qFront);

        return queue[index];
    }
    // push packet to queue
    protected boolean pushPacket(Packet p) {
        if (this.qFront == increment(this.qBack)) {
            // the queue is full --> fail to add

            return false;
        } else {
            // the queue has room --> admit packet
            queue[this.qBack] = p;
            this.qBack = increment(this.qBack);

            return true;
        }
    }
}
