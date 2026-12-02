package redsim.traffic;
import redsim.packet.*;
import redsim.sim.DiscreteEventSimulator;
import redsim.sim.PacketArrivedEvent;
import redsim.NetworkingDevice.*;

public class Sink implements NetworkingDevice {
    private DiscreteEventSimulator simulator;
    private NetworkingDevice gateway;
    private double packetTravelTimeToGateway;

    private String name = "Sink";

    // Packet travel time is t_prop/time it takes for packet to travel from the Sink to the Gateway, for use in scheduling when ACK packets arrive at the gateway
    // In figure 4 of the research paper this is 2ms
    // We do not need the bandwidth from sink to gateway because Sink only sends ACK and those just take t_prop
    public Sink(DiscreteEventSimulator simulator, NetworkingDevice gateway, double packetTravelTimeToGateway) {
        this.simulator = simulator;
        this.gateway = gateway;

        this.packetTravelTimeToGateway = packetTravelTimeToGateway;
    }

    public void ReceivePacket(Packet packet) {
        Packet ackPaket = packet.generateACKForThisPacket(this, gateway, simulator.now());
        SendPacket(ackPaket);
    }

    public void SendPacket(Packet packet) {
        double ackArrivalTime = simulator.now() + packetTravelTimeToGateway;

        PacketArrivedEvent e = new PacketArrivedEvent(ackArrivalTime, packet, gateway);
        simulator.ScheduleEvent(e);
    }

    public void setName(String newName) {
        name = newName;
    }

    public String getName() {
        return name;
    }

    //This networking device finished sending a packet so we are ready to send another packet
    //Sink never uses this because ACK does not require transmission time
    public void OnTransmissionComplete(int packetId) {

    }

    /**    (non-Javadoc)
     * Nothing needs to be done because the Sink never sends a non-ACK packet and ACK packets don't get acknowledged
     * 
     * @see redsim.NetworkingDevice.NetworkingDevice#OnACKTimeout(int)
     */
    public void OnACKTimeout(int packetId) {

    }

}
