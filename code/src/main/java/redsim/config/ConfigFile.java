package redsim.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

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
        double wq = 0.0;
        double minTh = 0.0;
        double maxTh = 0.0;
        double maxP = 0.0;
        double typicalTransmissionTime = 0.0;
        RandomGenerator random;
        int randomSeed = 42;

        // get properties from file
        Properties loadProps = new Properties();
        try (FileInputStream inputFile = new FileInputStream(configPath)){
            loadProps.load(inputFile);

            wq = Double.parseDouble(loadProps.getProperty("wq"));
            minTh = Double.parseDouble(loadProps.getProperty("minTh"));
            maxTh = Double.parseDouble(loadProps.getProperty("maxTh"));
            maxP = Double.parseDouble(loadProps.getProperty("maxP"));
            typicalTransmissionTime = Double.parseDouble(loadProps.getProperty("typicalTransmissionTime"));
            randomSeed = Integer.parseInt(loadProps.getProperty("randomSeed"));
            
        } catch (IOException e) {
            e.printStackTrace();
        }

        // overwrite with args
        if (args.length !=0) {
            for(String arg : args) {
                if (arg.startsWith("--wq=")) {
                    wq = Double.parseDouble(arg.substring(5));
                }
                if (arg.startsWith("--minTh=")) {
                    minTh = Double.parseDouble(arg.substring(8));
                }
                if (arg.startsWith("--maxTh=")) {
                    maxTh = Double.parseDouble(arg.substring(8));
                }
                if (arg.startsWith("--maxP=")) {
                    maxP = Double.parseDouble(arg.substring(7));
                }
                if (arg.startsWith("--typicalTransmissionTime=")) {
                    typicalTransmissionTime = Double.parseDouble(arg.substring(26));
                }
                if (arg.startsWith("--randomSeed=")) {
                    randomSeed = Integer.parseInt(arg.substring(13));
                }
            }
        }

        // make random
        random = RandomGeneratorFactory.of("L32X64MixRandom").create(randomSeed);

        // assign the local variables to the static final variables
        this.wq = wq;
        this.minTh = minTh;
        this.maxTh = maxTh;
        this.maxP = maxP;
        this.typicalTransmissionTime = typicalTransmissionTime;
        this.random = random;
    }
}
