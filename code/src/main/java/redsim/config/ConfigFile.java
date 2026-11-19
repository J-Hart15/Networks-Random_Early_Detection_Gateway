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
    // public static final double wq;
    // public static final double minTh;
    // public static final double maxTh;
    // public static final double maxP;
    // public static final double typicalTransmissionTime;
    // public static final RandomGenerator random;
    
    // public static final long seed;
    // public static final int sourceCount;
    // public static final String outputDir;
    // public static final int qBufferSize;
    // public static final int sinkGatewayPropDelay;
    // public static final int[] sourceChannelDataRateInbps;
    // public static final double[]sourcePacketTravelTimeToGateway

    public ConfigFile(String configPath, String[] args) {
        // local variables to allow mutability while parsing args to overwrite the default config
        double wq;
        double minTh;
        double maxTh;
        double maxP;
        double typicalTransmissionTime;
        RandomGenerator random;
        long seed;
        int sourceCount;
        String outputDir;

        // overwrite with args
        if (args.length !=0) {
            for(String arg : args) {
                continue;
            }
        }

        // assign the local variables to the static final variables
    }
}
