package redsim.gateway;

import redsim.NetworkingDevice.*;
import redsim.sim.DiscreteEventSimulator;
import redsim.packet.*;
import redsim.queue.*;

public class Gateway implements NetworkingDevice {
    private DiscreteEventSimulator eventSimulator;

    public Gateway(DiscreteEventSimulator eventSimulator, Queue queue) {
        this.eventSimulator = eventSimulator;
    }


    public void ReceivePacket(Packet packet) {

    }

    public void SendPacket(Packet packet) {

    }

    //This networking device finished sending a packet so we are ready to send another packet
    public void OnTransmissionComplete(int packetId) {

    }

    /** 
     * This networking device was waiting for an ACK but it never came
     * 
     * @param packetId The ID of the packet we are expecting an ACK for
     */
    public void OnACKTimeout(int packetId) {

    }

}
