package redsim.NetworkingDevice;

import redsim.packet.Packet;


/*  The program flow should be:
        1: Source receives a new packet -> schedule new TransmissionCompleteEvent, 
        2. TransmissionCompleteEvent activates and calls OnTransmissioncomplete on this source -> source schedules when the packet should arrive 
            at the destination using PacketArrivedEvent and when this source should receive an ACK for the packet using AckTimeoutEvent
        3. PacketArrivedEvent activates, calls ReceivePacket on the destination 
        4. If it's the gateway and it drops the packet, the ActTimeoutEvent activates calling OnAckTimeout on the source letting it know it needs to slow down and retransmit the packet
            If it's the gateway and it does not drop the packet, the gateway schedules an ACK to arrive at the source before the timeout occurs. When the timeout does occur the source has the ACK so it does not slow down or retransmit the packet
            If it's the sink, it just immediately schedules an ACK to be sent

    See the README.md for this full project for a full flow
*/
public interface NetworkingDevice {
    /**
     * 
     * @return A human-readable name for this NetworkingDevie. Ex: source1, sink...
     */
    public String getName();
    public void ReceivePacket(Packet packet);
    public void SendPacket(Packet packet); 
    
    // This networking device finished sending a packet so we are ready to send another packet.
    public void OnTransmissionComplete(int packetId);   

    /** 
     * This networking device was waiting for an ACK but it never came
     * 
     * @param packetId The ID of the packet we are expecting an ACK for
     */
    public void OnACKTimeout(int packetId);             
}
