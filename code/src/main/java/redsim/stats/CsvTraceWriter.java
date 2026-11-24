package redsim.stats;

import java.io.IOException;
import java.nio.file.Path;

public class CsvTraceWriter implements AutoCloseable {
    public CsvTraceWriter(Path file) throws IOException{
        
    }

    public void logArrival(int ms, int packetId, int flowId, int queueLen, double avg, String decision){

    }
    public void logDeparture(int timeMs, int packetId, int flowId, int queueLen, double avg, int queuingDelayMs){

    }

    public static void replay(Path file, int simDuration) {
        
    }

    @Override
    public void close() throws IOException{
        
    }

}
