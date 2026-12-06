package redsim.gateway;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

import redsim.NetworkingDevice.*;
import redsim.sim.DiscreteEventSimulator;
import redsim.sim.PacketArrivedEvent;
import redsim.sim.TransmissionCompleteEvent;
import redsim.stats.*;
import redsim.packet.*;
import redsim.packet.Packet.PacketType;
import redsim.queue.*;
import redsim.traffic.*;

public class Gateway implements NetworkingDevice {
    private DiscreteEventSimulator eventSimulator;
    private Sink sink;
    private Queue queue;
    // The transmission link is busy sending a packet. Wait until this is done to send the next packet to SINK
    private boolean busyLink = false;

    // t_prop for source and sink
    private double packetTravelTimeToSinkInMS; 
    private int channelDataRateToSinkInbps;

    // Human readable name for getName
    private String name = "Gateway";

    private CsvTraceWriter trace;
    private FlowStats stats;

    // Admit time (ms) of each packet in the queue, in the same FIFO order as the queue
    private final ArrayDeque<Double> admitTimes = new ArrayDeque<>();

    // Data packet ID -> its source, so the sink's ACK can be forwarded back to the right source
    private final Map<Integer, NetworkingDevice> ackReturnTo = new HashMap<>();

    public Gateway(DiscreteEventSimulator eventSimulator, Sink sink, Queue queue, int channelDataRateToSinkInbps, double packetTravelTimeToSinkInMS) {
        this.eventSimulator = eventSimulator;
        this.sink = sink;
        this.queue = queue;

        this.channelDataRateToSinkInbps = channelDataRateToSinkInbps;
        this.packetTravelTimeToSinkInMS = packetTravelTimeToSinkInMS;
    }

    public void setSink(Sink sink) {
        this.sink = sink;
    }

    /*
        if ACK Packet:
            // ignore this pop the packet we are ACKing from the queue //ACK just means send next packet basically
            // Send the next packet in the queue
            if we are not in process of transmitting:
                sendPacket(popPacket)
        else:
            decision = onPacketArrival()

            if decision was ADMIT
                send ACK to sender of that Packet
            else:
                do nothing (don't send ACK)
    */
    @Override 
    public void ReceivePacket(Packet packet) {
        if (packet.getPacketType() == PacketType.ACK) {
            // ACK from the sink: forward it to the source that sent the data packet
            NetworkingDevice source = ackReturnTo.remove(packet.getReceivedPacketID());
            if (source != null)
                SendPacket(new Packet(this, source, 0, eventSimulator.now(), PacketType.ACK, packet.getReceivedPacketID()));
            return;
        }
        else {
            //ALL vars use ms now
            int queueLen = queue.queueSize();
            int sourceID = ((TrafficSource) packet.getSender()).getSourceID();

            Queue.Decision decision = queue.onPacketArrival(packet, eventSimulator.now());

            if (trace != null) trace.logArrival(eventSimulator.now(), packet.getID(), sourceID, queueLen, queue.average(), decision.name(), "ARRIVAL");

            if (decision == Queue.Decision.ADMIT) {
                admitTimes.add(eventSimulator.now());
                ackReturnTo.put(packet.getID(), packet.getSender());

                if (!busyLink) {
                    Packet nextPacket = popNext();
                    if (nextPacket != null) {
                        SendPacket(nextPacket);
                    }
                }
            }
            else {
                if (stats != null) stats.recordDrop(eventSimulator.now(), sourceID , decision.name());
            }
        }
    }

    private Packet popNext(){
        Packet packet = queue.popPacket(eventSimulator.now());
        if (packet == null) return null;

        int queueLen = queue.queueSize();
        int sourceID = ((TrafficSource) packet.getSender()).getSourceID();

        double delayMs = eventSimulator.now() - admitTimes.poll();
        
        if (trace != null) trace.logDeparture(eventSimulator.now(), packet.getID(), sourceID, queueLen, queue.average(), delayMs, "DEPARTURE");
        if (stats != null) stats.recordDeparture(sourceID, delayMs);

        return packet;
    }

    /*
        if packet type not ACK -> set link busy

        if packet is ACK:
            do not set the link as busy
            do not schedule transmission time but instead directly schedule reception of packet based on link time
        else (packet is DATA):
            create the packet 
                Transmission time is 
    */
    public void SendPacket(Packet packet) {
        if (packet.getPacketType() == PacketType.ACK) {
            double ackArrivalTime;
            if (packet.getDestination() instanceof TrafficSource) {
                double ackTravelTime = ((TrafficSource) packet.getDestination()).getPacketTravelTimeToGateway();
                ackArrivalTime = eventSimulator.now() + ackTravelTime;
            }
            else { // This should never happen because the SINK should never send DATA
                ackArrivalTime = eventSimulator.now() + packetTravelTimeToSinkInMS;
            }

            PacketArrivedEvent e = new PacketArrivedEvent(ackArrivalTime, packet, packet.getDestination());
            eventSimulator.ScheduleEvent(e);
        }
        else { //PacketType.DATA so we just forward this to the Sink
            busyLink = true;

            // Calculate Event Times
            // EX: 
            // Start with packet_size = 1000 bytes and channelDataRate = 1000000 bps (1 Mbps)
            // Packet size in bits = 1000 * 8 = 8000
            // channelDatarate = 1000000 bps / 1000 =  1000 bpms
            // Time to transmit = 8000 / 1000 = 8 ms
            int packetSizeInBits = packet.getSize() * 8;
            double timeToTransmit = (packetSizeInBits * 1000) / (double) channelDataRateToSinkInbps;
            double timeTransmissionEnds = eventSimulator.now() + timeToTransmit;
            double timePacketArrives = timeTransmissionEnds + packetTravelTimeToSinkInMS;
            // Create PacketArrivedEvent
            PacketArrivedEvent arrival = new PacketArrivedEvent(timePacketArrives, packet, sink);
            // Create and Schedule transmission complete event
            TransmissionCompleteEvent sendComplete = new TransmissionCompleteEvent(timeTransmissionEnds, this, arrival, eventSimulator);

            eventSimulator.ScheduleEvent(sendComplete);
        }
    }

    /* 
    This networking device finished sending a packet so we are ready to send another packet
    Pop the next packet and begin sending it
    set link not busy and send packet will set busy again
    */
    public void OnTransmissionComplete(int packetId) {
        busyLink = false;

        Packet nextPacket = popNext();

        if (nextPacket != null) {
            //busyLink = true;
            SendPacket(nextPacket);
        }
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public String getName() {
        return name;
    }

    public void setTrace(CsvTraceWriter trace){
        this.trace = trace;
    }

    public void setStats(FlowStats stats){
        this.stats = stats;
    }

    /** 
        This probably is never needed because SINK should never not send an ACK back
     * This networking device was waiting for an ACK but it never came
     * 
     * @param packetId The ID of the packet we are expecting an ACK for
     */
    public void OnACKTimeout(int packetId) {

    }
}
