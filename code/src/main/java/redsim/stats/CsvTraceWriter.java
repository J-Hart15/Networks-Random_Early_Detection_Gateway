package redsim.stats;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;

import java.util.Locale;
public class CsvTraceWriter implements AutoCloseable {
    private final Path filePath;
    private final PrintWriter outWriter;

    public CsvTraceWriter(Path file) throws IOException{
        this.filePath = file;
        this.outWriter = new PrintWriter(filePath.toFile());

        outWriter.printf(Locale.ROOT, "%s,%s,%s,%s,%s,%s,%s,%s\n", "Time(ms)", "Event", "Packet_ID", "Source_ID", "Queue_Length", "Avg", "Queue_Delay_(ms)", "Decision");
        
    }

    public void logArrival(double timeMs, int packetId, int sourceID, int queueLen, double avg, String decision, String event){
        outWriter.printf(Locale.ROOT, "%.5f,%s,%d,%d,%d,%.6f,,%s\n", timeMs, event, packetId, sourceID, queueLen, avg, decision);
    }
    public void logDeparture(double timeMs, int packetId, int sourceID, int queueLen, double avg, double queuingDelayMs, String event){
        outWriter.printf(Locale.ROOT, "%.5f,%s,%d,%d,%d,%.6f,%.6f,\n", timeMs, event, packetId, sourceID, queueLen, avg, queuingDelayMs);
    }
    public void logPacketSent(double timeMs, int packetId, int sourceID, String event){
        outWriter.printf(Locale.ROOT, "%.5f,%s,%d,%d,,,,\n", timeMs, event, packetId, sourceID);
    }

    public static void replay(Path filePath, double simDuration) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath.toFile()))) {
            String line;
            line = br.readLine();
            System.out.println(line);  
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                double timeMs = Double.parseDouble(values[0]);
                if (timeMs > simDuration) break;
                System.out.println(line);
                Thread.sleep(10);                      // small delay so it's readable
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() throws IOException{
        outWriter.close();
    }

}
