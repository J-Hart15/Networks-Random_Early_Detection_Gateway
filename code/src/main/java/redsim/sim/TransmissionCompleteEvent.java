package redsim.sim;

import redsim.NetworkingDevice.NetworkingDevice;
import redsim.packet.Packet;
import redsim.traffic.TrafficSource;

public class TransmissionCompleteEvent extends Event{
    private DiscreteEventSimulator simulator;
    private PacketArrivedEvent packetArrivedEvent;
    private NetworkingDevice sender;

    // the PacketArrivedEvent is scheduled once the transmission complete event activates
    public TransmissionCompleteEvent(int activationTime, NetworkingDevice sender, PacketArrivedEvent packetArrivedEvent, DiscreteEventSimulator simulator) {
        super(activationTime);

        this.packetArrivedEvent = packetArrivedEvent;
        this.simulator = simulator;
        this.sender = sender;
    }

    public void OnActivated() {
        simulator.ScheduleEvent(this.packetArrivedEvent);
        sender.OnTransmissionComplete(this.packetArrivedEvent.getPacket().getID());
    }
}