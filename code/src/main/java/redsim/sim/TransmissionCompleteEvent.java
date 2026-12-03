package redsim.sim;

import redsim.NetworkingDevice.NetworkingDevice;

public class TransmissionCompleteEvent extends Event{
    private DiscreteEventSimulator simulator;
    private PacketArrivedEvent packetArrivedEvent;
    private NetworkingDevice sender;

    // the PacketArrivedEvent is scheduled once the transmission complete event activates
    public TransmissionCompleteEvent(double activationTime, NetworkingDevice sender, PacketArrivedEvent packetArrivedEvent, DiscreteEventSimulator simulator) {
        super(activationTime);

        this.packetArrivedEvent = packetArrivedEvent;
        this.simulator = simulator;
        this.sender = sender;
    }

    public void OnActivated() {
        //This packet is finished downloading to the link. Schedule when it arrives at the destination
        simulator.ScheduleEvent(this.packetArrivedEvent);
        //The sender is done sending and so its link is no longer busy and may want to send a packet now
        sender.OnTransmissionComplete(this.packetArrivedEvent.getPacket().getID());
    }

    @Override 
    public String toString() {
        return "TransmissionCompleteEvent, sender=" + sender.getName() +  ", destination=" + packetArrivedEvent.getRecipientOfPacket().getName() + ", " + super.toString();
    }

    public NetworkingDevice getSender() {
        return sender;
    }

    public NetworkingDevice getDestination() {
        return packetArrivedEvent.getRecipientOfPacket();
    }
}