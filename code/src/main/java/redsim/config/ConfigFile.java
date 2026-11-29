package redsim.config;

import java.util.random.RandomGenerator;

/**
 * @param wq                       queue weight for the EWMA, in (0, 1]
 * @param minTh                    minimum threshold for avg, in packets
 * @param maxTh                    maximum threshold for avg, in packets, greater than minTh
 * @param maxP                     maximum value of pb, in (0, 1]
 * @param typicalTransmissionTime  s, the transmission time of a typical packet, in seconds
 * @param random                   seeded generator used for the "with probability pa" test
 */
public class ConfigFile {
    public final double wq;
    public final double minTh;
    public final double maxTh;
    public final double maxP;
    public final double typicalTransmissionTime;
    public final RandomGenerator random;

    public ConfigFile(String configPath, String[] args) {
        // local variables to allow mutability while parsing args to overwrite the default config
        double wq;
        double minTh;
        double maxTh;
        double maxP;
        double typicalTransmissionTime;
        RandomGenerator random;

        // overwrite with args
        if (args.length !=0) {
            for(String arg : args) {
                continue;
            }
        }

        // assign the local variables to the static final variables
        this.wq = wq;
        this.minTh = minTh;
        this.maxTh = maxTh;
        this.maxP = maxP;
        this.typicalTransmissionTime = typicalTransmissionTime;
        this.random = random;
    }
}
