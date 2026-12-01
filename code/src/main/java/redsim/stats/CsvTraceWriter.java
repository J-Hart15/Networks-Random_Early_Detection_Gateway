package redsim.stats;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;

import java.util.Locale;
public class CsvTraceWriter implements AutoCloseable {
    public Path filePath;
    public PrintWriter outWriter;

    public CsvTraceWriter(Path file) throws IOException{
        this.filePath = file;
        this.outWriter = new PrintWriter(filePath.toFile());

        outWriter.printf(Locale.ROOT, "%s,%s,%s,%s,%s,%s,%s,%s\n", "Time(ms)", "Event", "Packet_ID", "Source_ID", "Queue_Length", "Avg", "Queue_Delay_(ms)", "Decision");
        
    }

    public void logArrival(int timeMs, int packetId, int sourceID, int queueLen, double avg, String decision, String event){
        outWriter.printf(Locale.ROOT, "%d,%s,%d,%d,%d,%.6f,,%s\n", timeMs, event, packetId, sourceID, queueLen, avg, decision);
    }
    public void logDeparture(int timeMs, int packetId, int sourceID, int queueLen, double avg, int queuingDelayMs, String event){
        outWriter.printf(Locale.ROOT, "%d,%s,%d,%d,%d,%.6f,%d,\n", timeMs, event, packetId, sourceID, queueLen, avg, queuingDelayMs);
    }
    public void logPacketSent(int timeMs, int packetId, int sourceID, String event){
        outWriter.printf(Locale.ROOT, "%d,%s,%d,%d,,,,\n", timeMs, event, packetId, sourceID);
    }

    public static void replay(Path filePath, int simDuration) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath.toFile()))) {
            br.readLine(); //SKip Header
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                int timeMs = Integer.parseInt(values[0]);

                if (timeMs > simDuration) break;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void close() throws IOException{
        outWriter.close();
    }

}
