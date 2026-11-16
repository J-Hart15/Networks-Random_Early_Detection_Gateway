package redsim;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;


public class Main
{
    public Main() 
    {
        
    }
    

    public static void main(String []args)
    {
        //1. Load configs
        Properties props = new Properties();

        //Default read from config file  
        //Config file needs to ba .properties file
        String configPath = "config/ConfigFile.properties";

        //1.a
        for (String cliArgs : args){
            if (cliArgs.startsWith("--config_path")){
                configPath = cliArgs.substring("--config_path".length());
            }
        }
        // 1.b
        try (Reader reader = Files.newBufferedReader(Path.of(configPath), StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load configuration file " + configPath, e);
        }
        //1.c
        for (String cliArgs : args){
            if (!cliArgs.startsWith("--") || !cliArgs.contains("=") || !cliArgs.startsWith("--config_path ")) continue;

            String keyVal [] = cliArgs.substring(2).split("=",2);
            props.setProperty(keyVal[0], keyVal[1]);
        }

        long seed       = Long.parseLong(req(props, "seed"));
        int durationMs = Integer.parseInt(req(props, "duration_ms"));
        String queueType  = req(props, "queue.type");
        double wq         = Double.parseDouble(req(props, "red.wq"));
        
        //2. Random Engine

        //3. Inialize sim

        //4. Create output/ trace

        //5. Initalize Topology

        //6. Start Sources

        //7. Console output if demo

        //8. Run

        //9. Finish and exit

    }
}
