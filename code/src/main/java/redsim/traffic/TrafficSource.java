package redsim.traffic;

import redsim.packet.*;
import redsim.sim.DiscreteEventSimulator;
import redsim.NetworkingDevice.*;
import redsim.gateway.Gateway;

import java.util.ArrayDeque;

/**
 * 
 * TrafficSource
 * 
 * TODO: Still need to implement the TCP algorithm including the sliding window, slow-start, as well as Poisson&Pareto distributions
 */
public class TrafficSource implements NetworkingDevice {
    private ArrayDeque<Packet> packetsToSend; 
    private DiscreteEventSimulator simualator;
    private Gateway gateway;

    // Data rate in bps for the channel between this source and sink. 
    // In figure 4 of the research paper this is 100Mbps so channelDataRate = 100*10^6 or 100,000,000 bps
    private int channelDataRate;

    // Time for a sent packet to arrive at the Gateway, in milliseconds ms
    // In figure 4, this is 1ms for sink 1, 4ms for sink 2...
    // Used when calculating schedule time for PacketRecievedEvent
    private int packetTravelTimeToGateway;

    public TrafficSource(DiscreteEventSimulator simualator, Gateway gateway, int channelDataRateInbps, int packetTravelTimeToGateway) {
        this.packetsToSend = new ArrayDeque<Packet>();

        this.simualator = simualator;
        this.gateway = gateway;
        this.channelDataRate = channelDataRateInbps;
        this.packetTravelTimeToGateway = packetTravelTimeToGateway;

    }

    public void GetNewPacketToSend(Packet packet) {
        this.packetsToSend.add(packet);

        // TODO if we are not actively transmitting a packet already, begin transmitting a packet now
    }

    public void ReceivePacket(Packet packet) {

    }

    public void SendPacket(Packet packet) {

    }
    
    public void OnTransmissionComplete(int packetId) {

    }

    public void OnACKTimeout(int packetId) {

    }
}
