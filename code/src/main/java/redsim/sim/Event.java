package redsim.sim;

import redsim.NetworkingDevice.NetworkingDevice;
import redsim.packet.Packet;
import redsim.traffic.TrafficSource;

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
    private int activationTime;

    Event(int activationTime) {
        this.activationTime = activationTime;
    }

    public abstract void OnActivated();

    public int GetActivationTime() {
        return activationTime;
    }

    // This should be correct, as compareTo should return negative if this is less than other
    public int compareTo(Event o) {
        return o.GetActivationTime() - this.activationTime;
    }


    public class PacketArrivedEvent extends Event{
        private Packet packet;
        private NetworkingDevice recipientOfPacket;

        // Recipeint != final destination. i.e. source -> gateway -> sink but gateway is a recipient at some point
        public PacketArrivedEvent(int activationTime, Packet packet, NetworkingDevice recipientOfPacket) {
            super(activationTime);

            this.packet = packet;
            this.recipientOfPacket = recipientOfPacket;
        }

        public void OnActivated() {
            recipientOfPacket.ReceivePacket(packet);
        }

        public Packet getPacket() {
            return this.packet;
        }
    }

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

    // If we want to have the discrete event simulator decide when a source should have a new packet to send, this can be used
    public class SourceGetsNewPacketEvent extends Event {
        private Packet packet;
        private TrafficSource source;

        // Recipeint != final destination. i.e. source -> gateway -> sink but gateway is a recipient at some point
        public SourceGetsNewPacketEvent(int activationTime, Packet packet, TrafficSource source) {
            super(activationTime);

            this.packet = packet;
            this.source = source;
        }

        public void OnActivated() {
            source.GetNewPacketToSend(this.packet);
        }
    }

    // Source waits for ACK from 
    public class AckTimeoutEvent extends Event {
        private int packetId;
        private NetworkingDevice device;

        public AckTimeoutEvent(int activationTime, NetworkingDevice device) {
            super(activationTime);

            this.device = device;
        }

        public void OnActivated() {
            device.OnACKTimeout(packetId);
        }
    }
}
