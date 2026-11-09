package redsim.queue;

import redsim.packet.Packet;

public final class DropTailAlgorithm extends Queue {

    /* Methods */
    // Constructor
    public DropTailAlgorithm(int qSize) {
        super(qSize);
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
    
}
