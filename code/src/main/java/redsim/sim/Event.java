package redsim.sim;
/* 
    Event:
        - GetActivationTime
        - OnActivated

    PacketArrivedEvent
        - this.packet
        - Recipient OR Get recipient based on source and destination 
        - OnActivated -> call recipient.receivePacket(this.packet)
    
    // Assume senders are unable to send more than one packet at a time, so if a source wants to send 2 packets it has to start sending, wait until done sending, then send the next one
    TransmissionCompleteEvent
        - sender object
        - packet
        - method to schedule the packet arrived event when the packet actually arrives
    
    // Event signals to the source that is has a new packet to send, including packet information
    SourceGetsNewPacketEvent
*/

public abstract class Event implements Comparable<Event> {
    private double activationTime;

    Event(double activationTime) {
        this.activationTime = activationTime;
    }

    public abstract void OnActivated();

    public double GetActivationTime() {
        return activationTime;
    }

    // This should be correct, as compareTo should return negative if this is less than other
    public int compareTo(Event o) {
        Double thisActivationTime = Double.valueOf(this.activationTime);
        Double otherActivationTime = Double.valueOf(o.GetActivationTime());

        return thisActivationTime.compareTo(otherActivationTime);
    }

    @Override 
    public String toString() {
        return "activation_time=" + activationTime;
    }
    
}