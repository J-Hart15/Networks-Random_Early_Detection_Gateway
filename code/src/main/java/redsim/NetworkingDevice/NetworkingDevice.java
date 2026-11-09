package redsim.NetworkingDevice;

import redsim.packet.Packet;

public interface NetworkingDevice {
    public void ReceivePacket(Packet packet);
    public void SendPacket();
    public void OnTransmissionComplete(int packetId);   //This networking device finished sending a packet so we are ready to send another packet
    public void OnACKTimeout(int packetId);             //This networking device was waiting for an ACK but it never came
}
