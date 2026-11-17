package redsim;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;

import redsim.config.ConfigFile;
public class Main
{
    public Main() 
    {
        
    }
    public static void main(String []args)
    {
        //1. Load configs
        String configPath = "configs/base.properties";
        List<String> cleanArgs = new ArrayList<>();
        for (String a : args) {
            if (a.startsWith("--config=")) configPath = a.substring("--config=".length());
            else cleanArgs.add(a);
        }
        ConfigFile cfg;
        try {
            cfg = new ConfigFile(configPath, cleanArgs.toArray(new String[0]));
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("error: " + e.getMessage());
            System.err.println("usage: java -jar redsim.jar [--config=path] [--key=value ...]");
            System.exit(1);
            return;
        }

        //2. Random Engine
        RandomGenerator masterRandom = new Random(cfg.seed);

        //3. Inialize sim

        //4. Create output/ trace

        //5. Initalize Topology

        //6. Start Sources

        //7. Console output if demo

        //8. Run

        //9. Finish and exit

    }
}
