package redsim.traffic;

import redsim.packet.*;
import redsim.sim.DiscreteEventSimulator;
import redsim.NetworkingDevice.*;
import redsim.gateway.Gateway;

/**
 * Newer imports
 */
import redsim.packet.Packet.PacketType;
import redsim.sim.AckTimeoutEvent;
import redsim.sim.PacketArrivedEvent;
import redsim.sim.SourceGetsNewPacketEvent;
import redsim.sim.TransmissionCompleteEvent;
import redsim.stats.CsvTraceWriter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;


import java.util.ArrayDeque;


/**
 * 
 * TrafficSource
 * 
 * TODO: Still need to implement the TCP algorithm including the sliding window, slow-start, as well as Poisson&Pareto distributions
 */
public class TrafficSource implements NetworkingDevice {
    // Human readable name for printing things
    private String name;
    
    private ArrayDeque<Packet> packetsToSend; 
    private DiscreteEventSimulator simulator;
    private Gateway gateway;

    // Data rate in bps for the channel between this source and sink. 
    // In figure 4 of the research paper this is 100Mbps so channelDataRate = 100*10^6 or 100,000,000 bps
    private int channelDataRate;

    // Time for a sent packet to arrive at the Gateway, in milliseconds ms
    // In figure 4, this is 1ms for sink 1, 4ms for sink 2...
    // Used when calculating schedule time for PacketRecievedEvent
    private double packetTravelTimeToGateway;

    //Stat Tracer for logging packet sends
    private CsvTraceWriter trace;

    private int sourceID;


/**
 * NEW CHANGES BELOW
 */

/**
 * Traffic Generator
 */

    public enum TrafficModel {POISSON, PARETO, PARETO_ON_OFF, NONE}

    private Random random;

    // Arrival
    private TrafficModel trafficModel = TrafficModel.POISSON;

    // Addressed for the sink, defaulting to gateway
    private NetworkingDevice destination;

    // Generated packet in bytes
    private int packetSizeBytes = 1000;

    // Average per millisecond (2000 packets/s)
    private double poissonRatePerMillisecond = 2.0;


    // Shape (alpha) and min gap (xm in ms)
    // Mean gap = alpha * xm / (alpha-1)
    private double paretoAlpha = 1.5, paretoXmMilliseconds = 0.5 / 3.0;

    // Shape (alpha) and min length (xm in ms) for on + off periods.
    // Smaller alpha = longer bursts + silences
    private double onAlpha = 1.5, onXm = 20.0;
    private double offAlpha = 1.5, offXm = 20.0;

    // Time between packets while on (0.1 milliseconds = 10,000 packets/s)
    private double peakIntervalMilliseconds = 0.1;

    // Exact time in milliseconds on period ends
    private double onPeriodEnd;

    // Exact time in milliseconds of next generated packet
    private double nextArrival;

    // Tells generated packets from ones given on the outside
    private Packet pendingGenerated;

    // Making sure traffic only runs once
    private boolean trafficStarted = false;

    /**
     * SLIDING DOOR ALGORITHM
     */

    private int base = 0;

    private int nextSeq = 0;

    private int highestSent = -1;

    // Packets sent but not slid yet
    private final Map<Integer, Packet> seqToPacket = new HashMap <>();

    // Match an ACK to its packet
    private final Map<Integer, Integer> idToSeq = new HashMap<>();

    // Sequence numbers already ACK, earlier then missing packet
    private final Set<Integer> ackedAboveBase = new HashSet<>();

    // Time in milliseconds from when the seqeuence number was last sent
    private final Map<Integer, Double> sendTime = new HashMap<>();

    // Already have been resent once
    private final Set<Integer> retransmitted = new HashSet<>();


    // Amount of packets that can be unacknowledged at once
    private double congestionWindow = 1.0;

    // {time ms, congestion window} each time the window changes, written to cwnd.csv for the window plot
    private final List<double[]> cwndLog = new ArrayList<>(List.of(new double[] {0, 1.0}));

    // Helps with loss detection for packet control
    private double slowStartThreshold = 64.0;

    // Any duplicated of ACKs spanding 3 or more = packet lost
    private int dupAckCount = 0;

    // If loss is repaired
    private boolean inFastRecovery = false;

    // Recovery will end once the base moves past it
    private int recoverySeq = -1;


    private double smoothRoundTripTime = -1;

    private double roundTripTimeVary = 0;

    // Length of waiting for ACK before resending
    private double retransmissionTimeout = 1000.0;

    // 200ms timeout allowed
    private static final double MIN_RetransmissionTimeout = 200;

    // 60s timeout allowed
    private static final double MAX_RetransmissionTimeout = 60_000;

    // Receiver window (packets): caps congestionWindow so fast-recovery inflation cannot grow without bound
    private double maxWindow = 64.0;

    private int timerSeq = -1;

    private double timerDeadline = -1;

    private boolean busyLink = false;
    
    // time link finishes packet being sent
    private double linkFree = 0.0;

    // Waiting for available link in sending order
    private final ArrayDeque<Packet> linkQueue = new ArrayDeque<>();

    private long packetsGenerated = 0, packetsSent = 0, retransmissions = 0, timeouts = 0, fastRetransmits = 0;

    public TrafficSource(String name, DiscreteEventSimulator simulator, Gateway gateway, int channelDataRateInbps, double packetTravelTimeToGateway, int sourceID) {
        this.name = name;
        // Random Traffic: No two runs will be the same
        this.random = new Random();
        
        this.packetsToSend = new ArrayDeque<Packet>();

        this.simulator = simulator;
        this.gateway = gateway;
        this.channelDataRate = channelDataRateInbps;
        this.packetTravelTimeToGateway = packetTravelTimeToGateway;
        this.destination = gateway;
        this.sourceID = sourceID;

    }


    // Random arriving packets with exponential distributed gaps.
    // We average the packets per second, giving smooth traffic and no long bursts/
    public void poissonTraffic(double packetsPerSecond, int packetSizeBytes){
        this.trafficModel = TrafficModel.POISSON;
        this.poissonRatePerMillisecond = packetsPerSecond / 1000.0;
        this.packetSizeBytes = packetSizeBytes;
    }

    // Gap between packets with given mean rate.
    // Shorter gaps with ranging long ones, traffic tends to burst more often.
    public void paretoTraffic(double alpha, double packetsPerSecond, int packetSizeBytes){
        if (alpha <= 1.0) throw new IllegalArgumentException("Alpha must be > 1 for the mean rate");
        this.trafficModel = TrafficModel.PARETO;
        this.paretoAlpha = alpha;
        double meanGapMilliseconds = 1000.0 / packetsPerSecond;
        this.paretoXmMilliseconds = meanGapMilliseconds * (alpha - 1.0) / alpha;
        this.packetSizeBytes = packetSizeBytes;
    }


    // On (peak rate) and off (silent), using Pareto-distributed lengths
    // Mean rate = peak * meanOn / (meanOn + meanOff), where mean = alpha * xm / (alpha - 1) 
    public void paretoOnOffTraffic(double onAlpha, double onXmMilliseconds, double offAlpha, double offXmMilliseconds, double peakPacketsPerSecond, int packetSizeBytes){
        this.trafficModel = TrafficModel.PARETO_ON_OFF;
        this.onAlpha = onAlpha;
        this.onXm = onXmMilliseconds;
        this.offAlpha = offAlpha;
        this.offXm = offXmMilliseconds;
        this.peakIntervalMilliseconds = 1000.0 / peakPacketsPerSecond;
        this.packetSizeBytes = packetSizeBytes;
    }

    // Only outside scheduled packets sent
    public void noTraffic(){
        this.trafficModel = TrafficModel.NONE;
    }

    // Gateway addressing generated packets to the sink
    public void setDestiniation (NetworkingDevice sink){
        this.destination = sink;
    }


    // Setting random seed
    // Own stream, same seed gives same traffic
    public void setSeed(long seed){
        this.random = new Random(seed);
    }

    // Receiver window cap, in packets
    public void setMaxWindow(int maxWindow){
        this.maxWindow = maxWindow;
    }


    // Start of first genereated packet
    // Called once after configuration and before starting simulation
    public void startTraffic(double startTimeMilliseconds){
        if (trafficStarted || trafficModel == TrafficModel.NONE)
            return;
        trafficStarted = true;
        
        if (trafficModel == TrafficModel.POISSON){
            nextArrival = startTimeMilliseconds + exponential(poissonRatePerMillisecond);
        } else if (trafficModel == TrafficModel.PARETO){
            nextArrival = startTimeMilliseconds + pareto(paretoAlpha, paretoXmMilliseconds);
        } else {
            nextArrival = startTimeMilliseconds;
            onPeriodEnd = startTimeMilliseconds + pareto(onAlpha, onXm);
        }
        scheduleNextGeneratedPacket();
    }



    // Packet queued, sent when window allows
    // If came from source's generator, next packet is scheduled
    public void GetNewPacketToSend(Packet packet) {
        if (packet == pendingGenerated){
            packetsGenerated++;
            nextArrival = arrivalPacket(nextArrival);
            scheduleNextGeneratedPacket();
        }
        this.packetsToSend.add(packet);
        trySendWithinWindow();
    }


    // Measures round trip time, sliding window, grows slow start/congestion avoidance,
    // then counts any duplicate ACKs for losses
    public void ReceivePacket(Packet packet) {
        if (packet.getPacketType() != PacketType.ACK)
            return;
        Integer seqObj = idToSeq.get(packet.getReceivedPacketID());
        if (seqObj == null)
            return;
        int seq = seqObj;

        if (seq < base || ackedAboveBase.contains(seq))
            return;

        if (!retransmitted.contains(seq) && sendTime.containsKey(seq)){
            updateRto(simulator.now() - sendTime.get(seq));
        }
        ackedAboveBase.add(seq);

        int oldBase = base;
        
        while (ackedAboveBase.remove(base)){
            forget(base);
            base++;
        }

        int newlyAcked = base - oldBase;

        if (nextSeq < base)
            nextSeq = base;

        if (newlyAcked > 0){
            if (inFastRecovery){
                if (base > recoverySeq){
                    inFastRecovery = false;
                    congestionWindow = Math.min(slowStartThreshold, networkSize()+1);
                } else {
                    retransmit(base);
                    congestionWindow = Math.max(congestionWindow - newlyAcked + 1, 1.0);
                }
            } else if (congestionWindow < slowStartThreshold){
                congestionWindow += 1; // at most +1 per ACK, else a big cumulative jump bursts the whole window
            } else {
                congestionWindow += (double) newlyAcked / congestionWindow;
            }
            dupAckCount = 0;
            restartTimer();
        } else {
            dupAckCount++;

            if (dupAckCount == 3 && !inFastRecovery){
                fastRetransmits++;
                slowStartThreshold = Math.max(networkSize() / 2.0, 2.0);
                congestionWindow = slowStartThreshold + 3;
                inFastRecovery = true;
                recoverySeq = highestSent;
                retransmit(base);
                restartTimer();
            } else if (inFastRecovery) {
                congestionWindow += 1;
            }
        }
        congestionWindow = Math.min(congestionWindow, maxWindow);
        logCwnd();
        trySendWithinWindow();
    }


    // Packet sent onto the link for gateway one at a time
    // If busy traffic, then packet waits in linkQueue
    public void SendPacket(Packet packet) {
        if (busyLink){
            linkQueue.add(packet);
            return;
        }
        startTransmission(packet, Math.max(simulator.now(), linkFree));
    }
    

    // When last bit of packet has left the source, 
    // starting next waiting packet if applicable
    public void OnTransmissionComplete(int packetId) {
        busyLink = false;
        if (!linkQueue.isEmpty()){
            startTransmission(linkQueue.poll(), linkFree);
        }
    }


    // If unacknowledged packet expires, TCP assumes loss,
    // then everthing from base resends
    public void OnACKTimeout(int packetId) {
        if (timerSeq == -1 || timerSeq != base || !seqToPacket.containsKey(base))
            return;
        if (simulator.now() < timerDeadline) return;

        timeouts++;
        slowStartThreshold = Math.max(networkSize() / 2.0, 2.0);
        congestionWindow = 1.0;
        dupAckCount = 0;
        inFastRecovery = false;
        retransmissionTimeout = Math.min(retransmissionTimeout * 2, MAX_RetransmissionTimeout);
        logCwnd();

        nextSeq = base;
        timerSeq = -1;
        trySendWithinWindow();

        if (timerSeq == -1)
            restartTimer();
    }


    // Sending packets at exact time, schedules TransmissionCompleteEvent,
    // schedules arrival at gateway
    private void startTransmission(Packet packet, double startTime){
        busyLink = true;
        linkFree = startTime + packet.getSize() * 8.0 * 1000.0 / channelDataRate;
        Double doneAt = Math.max(linkFree, simulator.now());

        PacketArrivedEvent arrival = new PacketArrivedEvent(doneAt + packetTravelTimeToGateway, packet, gateway);
        simulator.ScheduleEvent((new TransmissionCompleteEvent(doneAt, this, arrival, simulator)));
    }


    // Creating next generated packet and schedules a new packet event at nextArrival
    private void scheduleNextGeneratedPacket(){
        double t = Math.max(nextArrival, simulator.now());

        pendingGenerated = new Packet(this, destination, packetSizeBytes, t, PacketType.DATA, -1);

        simulator.ScheduleEvent(new SourceGetsNewPacketEvent(t, pendingGenerated, this));
    }

    // When packet AFTER the one at time 't' arrives
    private double arrivalPacket(double t){
        if (trafficModel == TrafficModel.POISSON){
            return t + exponential(poissonRatePerMillisecond);
        }
        if (trafficModel == TrafficModel.PARETO){
            return t + pareto(paretoAlpha, paretoXmMilliseconds);
        }
        double next = t + peakIntervalMilliseconds;
        
        if (next <= onPeriodEnd)
            return next;

        double nextOnStart = onPeriodEnd + pareto(offAlpha, offXm);
        onPeriodEnd = nextOnStart + pareto(onAlpha, onXm);
        return nextOnStart;
    }


    // Sampling randomized from exp distribution (Poisson process gaps)
    private double exponential(double lambda){
        return -Math.log(1.0 - random.nextDouble()) / lambda;
    }

    // Sampling randomized from Pareto distribution
    private double pareto(double alpha, double xm){
        return xm / Math.pow(1.0 - random.nextDouble(), 1.0 / alpha);
    }


    // If window allows, sends packets
    // Resending packets needed, then new data
    private void trySendWithinWindow(){
        int window = (int) Math.max(1, Math.floor(congestionWindow));
        
        while (nextSeq < base + window){
            if (ackedAboveBase.contains(nextSeq)){
                nextSeq++;
                continue;
            }
            Packet p = seqToPacket.get(nextSeq);
            boolean isRetransmission = (p != null);
            if (p == null){
                if (packetsToSend.isEmpty())
                    break;
                p = packetsToSend.poll();
                seqToPacket.put(nextSeq, p);
                idToSeq.put(p.getID(), nextSeq);
            }
            transmit(nextSeq, p, isRetransmission);
            nextSeq++;
        }
    }

    // Resending a packet
    private void retransmit(int seq){
        Packet p = seqToPacket.get(seq);
        if (p != null)
            transmit(seq, p, true);
    }

    
    // Records transmission, handing packet to link,
    // then starting timer if none running
    private void transmit(int seq, Packet p, boolean isRetransmission){
        packetsSent++;

        if (isRetransmission){
            retransmissions++;
            retransmitted.add(seq);
        }
        sendTime.put(seq, simulator.now());
        highestSent = Math.max(highestSent, seq);
        SendPacket(p);
        if (trace != null) trace.logPacketSent(simulator.now(), p.getID(), sourceID,
                isRetransmission ? "RETRANSMISSION" : "PACKET_SENT");

        if (timerSeq == -1)
            restartTimer();
    }


    // Once base has moved past the sequence number
    private void forget(int seq){
        Packet p = seqToPacket.remove(seq);
        if (p != null) idToSeq.remove(p.getID());
        sendTime.remove(seq);
        retransmitted.remove(seq);
    }

    
    // Packets currently in network
    private int networkSize(){
        return Math.max(highestSent - base + 1 - ackedAboveBase.size(), 0);
    }

    // Updating round-trip time with new measurement,
    // then recalculating the timeout
    private void updateRto(double sampleMilliseconds){
        if (smoothRoundTripTime < 0){
            smoothRoundTripTime = sampleMilliseconds;
            roundTripTimeVary = sampleMilliseconds / 2.0;
        } else {
            roundTripTimeVary = 0.75 * roundTripTimeVary + 0.25 * Math.abs(smoothRoundTripTime - sampleMilliseconds);
            smoothRoundTripTime = 0.875 * smoothRoundTripTime + 0.125 * sampleMilliseconds;
        }
        retransmissionTimeout = Math.max(MIN_RetransmissionTimeout, Math.min(smoothRoundTripTime + 4 * roundTripTimeVary, MAX_RetransmissionTimeout));
    }

    
    // Timer resets based off oldest unack packet
    private void restartTimer(){
        if (!seqToPacket.containsKey(base)){
            timerSeq = -1;
            return;
        }
        timerSeq = base;
        timerDeadline = simulator.now() + retransmissionTimeout;
        simulator.ScheduleEvent((new AckTimeoutEvent(timerDeadline, this)));
    }

    public void setTrace(CsvTraceWriter trace){
        this.trace = trace;
    }

    // GETTERS

    public double getPacketTravelTimeToGateway() {
        return packetTravelTimeToGateway;
    }

    public double getCongestionWindow(){
        return congestionWindow;
    }

    public double getSlowStartThreshold(){
        return slowStartThreshold;
    }

    public double getRetransmissionTimeout(){
        return retransmissionTimeout;
    }

    public int getPacketsDelivered(){
        return base;
    }

    public long getPacketsGenerated(){
        return packetsGenerated;
    }

    public long getPacketsSent(){
        return packetsSent;
    }

    public long getRetransmissions(){
        return retransmissions;
    }

    public long getTimeouts(){
        return timeouts;
    }

    public long getFastRetransmits(){
        return fastRetransmits;
    }
    public int getSourceID(){
        return sourceID;
    }

    public List<double[]> getCwndLog(){
        return cwndLog;
    }

    private void logCwnd(){
        if (cwndLog.get(cwndLog.size() - 1)[1] != congestionWindow)
            cwndLog.add(new double[] {simulator.now(), congestionWindow});
    }

    public String getName() {
        return name;
    }
    public void setName(String newName) {
        name = newName;
    }
}
