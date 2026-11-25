package redsim.queue;

import redsim.packet.Packet;

public final class DropTailAlgorithm extends Queue {

    /* Methods */
    // Constructor
    public DropTailAlgorithm(int qSize) {
        super(qSize);
    }

    // Decision method
    //This method was already in Queue just need to override, didnt need to repeat logic
    @Override
    public Decision onPacketArrival(Packet p, double time) {
        return pushPacket(p) ? Decision.ADMIT : Decision.BUFFER_FULL;
    }
    
}
