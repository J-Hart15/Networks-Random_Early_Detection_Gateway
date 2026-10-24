package redsim.queue;

import java.util.Objects;
import java.util.random.RandomGenerator;


//Gateway Algo - Figure 1

/*
public static void packetMarkProb()
{
    for each packet arrival - check buffer?
        float avg = calc mean queu size
        if (minQueueSize <= avg && avg < maxQueueSize){
            p = calc prob

            with probability p:
                mark arriving packets
        }

        else if (maxQueueSize <=avg){
            mark all arriving packet
        }
}

*/
/**
 * The Random Early Detection gateway algorithm, as given in Figure 2
 *
 * Figure 2, for reference:
 * <pre>
 * Initialization:
 *     avg   &lt;- 0
 *     count &lt;- -1
 * for each packet arrival
 *     calculate the new average queue size avg:
 *         if the queue is nonempty
 *             avg &lt;- (1 - wq) avg + wq q
 *         else
 *             m   &lt;- f(time - q_time)
 *             avg &lt;- (1 - wq)^m avg
 *     if minth &lt;= avg &lt; maxth
 *         increment count
 *         calculate probability pa:
 *             pb &lt;- maxp (avg - minth) / (maxth - minth)
 *             pa &lt;- pb / (1 - count pb)
 *         with probability pa:
 *             mark the arriving packet
 *             count &lt;- 0
 *     else if maxth &lt;= avg
 *         mark the arriving packet
 *         count &lt;- 0
 *     else count &lt;- -1
 * when queue becomes empty
 *     q_time &lt;- time
 * </pre>
 * 
 */


public final class RedAlgorithm {

    /** What to do with an arriving packet. In this simulator a marked packet is dropped. */
    public enum Decision {
        /** avg below minth, or the random test passed: admit the packet. */
        ADMIT,
        /** minth &lt;= avg &lt; maxth and the packet was marked with probability pa. */
        RAND_DROP,
        /** avg &gt;= maxth: every arriving packet is marked. */
        FORCED_DROP
    }

    // Fixed parameters in Config/
    private final double wq;
    private final double minTh;
    private final double maxTh;
    private final double maxP;
    
    private final double typicalTransmissionTime;
    private final RandomGenerator random;

    // Saved variables
    private double avg = 0.0;
    private double qTime = 0.0;
    private int count = -1;

    // Probabilities from the most recent arrival
    private double lastPb = 0.0;
    private double lastPa = 0.0;

    /**
     * @param wq                       queue weight for the EWMA, in (0, 1]
     * @param minTh                    minimum threshold for avg, in packets
     * @param maxTh                    maximum threshold for avg, in packets, greater than minTh
     * @param maxP                     maximum value of pb, in (0, 1]
     * @param typicalTransmissionTime  s, the transmission time of a typical packet, in seconds
     * @param random                   seeded generator used for the "with probability pa" test
     */
    public RedAlgorithm(double wq, double minTh, double maxTh, double maxP,
                        double typicalTransmissionTime, RandomGenerator random) {
        if (!(wq > 0.0 && wq <= 1.0)) {
            throw new IllegalArgumentException("wq must be in (0, 1]: " + wq);
        }
        if (!(minTh >= 0.0 && minTh < maxTh)) {
            throw new IllegalArgumentException("need 0 <= minTh < maxTh: " + minTh + ", " + maxTh);
        }
        if (!(maxP > 0.0 && maxP <= 1.0)) {
            throw new IllegalArgumentException("maxP must be in (0, 1]: " + maxP);
        }
        if (!(typicalTransmissionTime > 0.0)) {
            throw new IllegalArgumentException(
                    "typical transmission time must be positive: " + typicalTransmissionTime);
        }

        this.wq = wq;
        this.minTh = minTh;
        this.maxTh = maxTh;
        this.maxP = maxP;
        this.typicalTransmissionTime = typicalTransmissionTime;
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Runs Figure 2's per-arrival steps: updates avg, then decides whether to mark the packet.
     *
     * @param q    instantaneous queue size seen by the arriving packet, before it is enqueued
     * @param time current simulated time, in seconds
     */
    public Decision onPacketArrival(int q, double time) {
        updateAverage(q, time);

        if (avg >= minTh && avg < maxTh) {
            count++;
            lastPb = maxP * (avg - minTh) / (maxTh - minTh);
            

            lastPa = lastPb/(1 - count * lastPb);

            if (lastPa < 0){
                lastPa = 1;
            } 

            //If a generate double is lesss than the prob level then it is dropped
            if (random.nextDouble() < lastPa) {
                count = 0;
                return Decision.RAND_DROP;
            }
            return Decision.ADMIT;
        }

        if (avg >= maxTh) {
            lastPb = 1.0;
            lastPa = 1.0;
            count = 0;
            return Decision.FORCED_DROP;
        }

        lastPb = 0.0;
        lastPa = 0.0;
        count = -1;
        return Decision.ADMIT;
    }

    private void updateAverage(int q, double time) {
            if (q > 0) {
                avg = (1.0 - wq) * avg + wq * q;
            } else {
                double m = Math.max(0.0, time - qTime) / typicalTransmissionTime;
                avg = Math.pow(1.0 - wq, m) * avg;
            }
        }

    /** Figure 2, "when queue becomes empty": records the start of the idle period. */
    public void onQueueEmpty(double time) {
        qTime = time;
    }


    //GETTERS

    /** Current average queue size, as computed at the most recent arrival. */
    public double average() {
        return avg;
    }

    /** Packets since the last marked packet; -1 while avg is below minth. */
    public int count() {
        return count;
    }

    /** Start of the current (or most recent) idle period. */
    public double idleStartTime() {
        return qTime;
    }

    /** pb computed at the most recent arrival (0 below minth, 1 at or above maxth). */
    public double lastInitialProbability() {
        return lastPb;
    }

    /** pa used at the most recent arrival (0 below minth, 1 at or above maxth). */
    public double lastDropProbability() {
        return lastPa;
    }
}
