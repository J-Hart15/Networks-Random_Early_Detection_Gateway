package redsim.traffic;

import redsim.packet.*;
import redsim.NetworkingDevice.*;

import java.util.ArrayDeque;


public class TrafficSource implements NetworkingDevice {
    private ArrayDeque<Packet> packetsToSend; 

    public TrafficSource() {
        this.packetsToSend = new ArrayDeque<Packet>();

    }

    public void GetNewPacketToSend(Packet packet) {
        this.packetsToSend.add(packet);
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
