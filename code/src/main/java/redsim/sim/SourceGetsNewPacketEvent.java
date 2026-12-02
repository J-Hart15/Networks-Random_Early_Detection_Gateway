package redsim.sim;

import redsim.packet.Packet;
import redsim.traffic.TrafficSource;

// If we want to have the discrete event simulator decide when a source should have a new packet to send, this can be used
public class SourceGetsNewPacketEvent extends Event {
    private Packet packet;
    private TrafficSource source;

    // Recipeint != final destination. i.e. source -> gateway -> sink but gateway is a recipient at some point
    public SourceGetsNewPacketEvent(double activationTime, Packet packet, TrafficSource source) {
        super(activationTime);

        this.packet = packet;
        this.source = source;
    }

    public void OnActivated() {
        source.GetNewPacketToSend(this.packet);
    }

    @Override 
    public String toString() {
        return "SourceGetsNewPacketEvent, source=" + source.getName() + ", " + super.toString();
    }

    public TrafficSource getSource() {
        return source;
    }
}