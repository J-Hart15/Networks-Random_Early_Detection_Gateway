package redsim.sim;
import redsim.packet.*;
import redsim.NetworkingDevice.*;

public class PacketArrivedEvent extends Event{
    private Packet packet;
    private NetworkingDevice recipientOfPacket;

    // Recipeint != final destination. i.e. source -> gateway -> sink but gateway is a recipient at some point
    public PacketArrivedEvent(double activationTime, Packet packet, NetworkingDevice recipientOfPacket) {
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

    @Override 
    public String toString() {
        return "PacketArrivedEvent, " + super.toString();
    }
}