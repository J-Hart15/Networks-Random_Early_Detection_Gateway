package redsim.queue;

import redsim.packet.Packet;

public abstract class Queue {

    /* Fields */
    protected final Packet[] queue;
    protected int qFront, qBack; // indexes for front of queue and back of queue

    public enum Decision {
         /** BOTH - RED - avg below minth, or the random test passed: admit the packet. */
        ADMIT,
        /** RED: minth &lt;= avg &lt; maxth and the packet was marked with probability pa. */
        RAND_DROP,
        /** RED: avg &gt;= maxth: every arriving packet is marked. */
        FORCED_DROP,
        // The physical buffer is full (Drop Tail, or RED with a full buffer).
        BUFFER_FULL
    }

    // Constructor
    public Queue(int qSize) {
        if (qSize <= 0) throw new IllegalArgumentException("queue size must be > 0: " + qSize);
        this.queue = new Packet[qSize+1]; // create queue
        this.qFront = 0;
        this.qBack = 0;
    }

    /** Average queue size for the trace; Drop Tail keeps none, so it reports the instantaneous size. RED overrides this. */
    public double average() {
        return queueSize();
    }

    /**
     * 
     * @param p Packet
     * @param time current simulated time, in ms
     * @return Packet Decision Decision
     * @see redsim.queue.Queue.Decision
     */
    public abstract Decision onPacketArrival(Packet p, double time);
    
    public int queueSize(){
        return ((qBack - qFront + queue.length) % queue.length);
    }

    // helper method for incrementing index w/ wraparound
    protected int increment(int i) {
        return (i + 1) % queue.length;
    }

    /**
     * pop a packet from the queue
     * @param time Time of popping this packet
     * @return The Packet we just popped or Null if queue is empty
     */
    public Packet popPacket(double time) {
        if (qFront == qBack) return null;
        Packet p = queue[qFront];
        queue[qFront] = null; //Free that space in queue so there isnt any references to already popped packets
        this.qFront = increment(this.qFront);
        if (qFront == qBack) onQueueEmpty(time); //For RED Algo
        return p;
    }

    /** Called when the last packet leaves; RED overrides it to start the idle period. */
    protected void onQueueEmpty(double time) {
    }

    /**
     * push packet to queue
     * @param p Packet
     * @return True if packet added to queue and False if not because Queue is full
     */
    protected boolean pushPacket(Packet p) {
        if (this.qFront == increment(this.qBack)) {
            // the queue is full --> fail to add
            return false;
        } 
        //dont need an else
        // the queue has room --> admit packet
        queue[this.qBack] = p;
        this.qBack = increment(this.qBack);

        return true;
    }
    
}
