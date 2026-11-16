package redsim;

import redsim.ConfigFile;

import java.io.IOException;
import java.util.ArrayList;

public class Main
{
    public Main() 
    {
        
    }
    public static void main(String []args)
    {
        //1. Load configs

        //Default read from config file  
        //Config file needs to ba .properties file
        String configPath = "config/ConfigFile.properties";
        ArrayList<String> arrayListArgs = new ArrayList<>();

        //--thing=$$
        //1.a
        for (String cliArgs : args){
            if (!cliArgs.startsWith("--")) continue; 

            if (cliArgs.startsWith("--config_path="))
            {
                configPath = cliArgs.substring("--config_path=".length());
            }
            arrayListArgs.add(cliArgs);
        }
        String[] cleanedArgs = arrayListArgs.toArray(new String [^0^]);

        ConfigFile configs = new ConfigFile(configPath, cleanedArgs);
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
