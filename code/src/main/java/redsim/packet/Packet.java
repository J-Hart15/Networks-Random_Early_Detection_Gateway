package redsim.packet;

import redsim.NetworkingDevice.*;

public class Packet {
    // ID of next packet to be created
    // Ensures all packets have unique ID's 
    // Use the getter method instead so we always increment
    private static int globalPacketID = 0;

    /** What the packet does. */
    public enum PacketType {
        /** This packet carries dummy data to be sent to the SINK */
        DATA,
        /** This packet is the acknowledgement packet for another packet whose ID is this packet's payload */
        ACK
    }

    private int id;
    private NetworkingDevice sender;      // Sender of this packet. Should be updated every time the packet is passed along
    private NetworkingDevice destination; // We could do this as "Gateway or Sink or Sender1"
    private int size;           // Size in Bytes 
    private double timestamp;      // Time packet sent, in milliseconds since simulation began (for logging)
    private PacketType type;    // DATA if this is sent from a sender or ACK if acknowledging arrival of another packet
    // If this is ACK packet this is the ID of the packet this acknowledges
    // else dummy field not needed
    // Doing it this way avoids complication of subclassing
    private int ackOtherPacketID;        
    
    public Packet(NetworkingDevice sender, NetworkingDevice destination, int size, double timestamp, PacketType type, int ackOtherPacketID) {

        if (type == PacketType.ACK && ackOtherPacketID < 0) { 
            throw new IllegalArgumentException("Acknowledgement packets must reference another packet's ID");
        }

        this.id = getNextPacketID();
        this.sender = sender;
        this.destination = destination;
        this.size = size;
        this.timestamp = timestamp;
        this.type = type;
        this.ackOtherPacketID = ackOtherPacketID;
    }
    
    // Use this instead of the underlying static variable 
    private int getNextPacketID() {
        // Could simplify to "return globalPacketID++" but that is confusing
        int nextID = globalPacketID;
        globalPacketID++;
        return nextID;
    }

    /** Make a packet to acknowledge receipt of this data packet
     * 
     * @param sender        who is sending the ACK. May NOT be the same as final destination of this packet (gateway sends ACK for packet destined to SINK)
     * @param destination   who is receiving the ACK
     * @param timestamp     when the packet was sent (for logging)
     */
    public Packet generateACKForThisPacket(NetworkingDevice sender, NetworkingDevice destination, double timestamp) {
        return new Packet(sender, destination, 0, timestamp, PacketType.ACK, this.id);
    }

    public int getID() {
        return id;
    }

    public NetworkingDevice getSender() {
        return sender;
    }

    public NetworkingDevice getDestination() {
        return destination;
    }

    public int getSize() {
        return size;
    }

    public double getCreationTimestamp() {
        return timestamp;
    }

    public PacketType getPacketType() {
        return type;
    }

    // An ACK packet acknowledges reciept of another packet. 
    // This gets the ID of the packet this ACK packet acknowledges the receipt of
    public int getReceivedPacketID() {
        return ackOtherPacketID;
    }

    @Override 
    public String toString() {
        return "Packet: sender=" + sender.getName() + ", destination=" + destination.getName() + ", ackOtherPacketID=" + ackOtherPacketID + ", timestamp=" + timestamp;
    }
}
