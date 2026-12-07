package redsim.stats;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.imageio.ImageIO;

public class PlotTrace {
    private static final int WIDTH = 2400, HEIGHT = 700;
    private static final int LEFT = 140, RIGHT = 60, TOP = 90, BOTTOM = 110;
    private static final Color INSTANT = new Color(120, 120, 120), AVERAGE = new Color(0, 90, 200);
    private static final Color[] DROP_COLOR = {new Color(240, 150, 0), new Color(210, 0, 0), new Color(130, 0, 170)};
    private static final String[] DROP_NAME = {"RAND_DROP", "FORCED_DROP", "BUFFER_FULL"};
    private static final Color[] FLOW_COLOR = {new Color(0, 90, 200), new Color(230, 120, 0), new Color(0, 150, 70), new Color(170, 0, 170)};

    Path tracePath;
    String title;

    // Filled by read(): each point is {time ms, value}
    final List<double[]> queue = new ArrayList<>();    // queue length after each arrival/departure
    final List<double[]> average = new ArrayList<>();  // avg seen by each arrival
    final List<double[]> drops = new ArrayList<>();    // {time, queue length, 0=RAND 1=FORCED 2=BUFFER_FULL}
    boolean isDropTail = true;                   // Drop Tail logs avg == queue length, so skip that line

    public PlotTrace(Path tracePath, String title){
        this.tracePath = tracePath;
        this.title = title;
    }


    public void createPlots(Path out, double fromMs, double toMs, double yMax) throws IOException{
        readTrace(fromMs, toMs);

        BufferedImage img = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        int x1 = LEFT, x2 = WIDTH - RIGHT, yTop = TOP, yBot = HEIGHT - BOTTOM;
        Scale sc = new Scale(fromMs, toMs, x1, x2, yMax, yTop, yBot);

        // grid, ticks and labels
        g.setStroke(new BasicStroke(1f));
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 26));
        double yStep = yMax > 50 ? 25 : 5;
        for (double yv = 0; yv <= yMax + 1e-9; yv += yStep) {
            int py = sc.y(yv);
            g.setColor(new Color(225, 225, 225));
            g.drawLine(x1, py, x2, py);
            g.setColor(Color.BLACK);
            g.drawString(String.format("%.0f", yv), x1 - 70, py + 9);
        }
        for (int k = 0; k <= 5; k++) {
            double xv = fromMs + (toMs - fromMs) * k / 5;
            int px = sc.x(xv);
            g.setColor(new Color(225, 225, 225));
            g.drawLine(px, yTop, px, yBot);
            g.setColor(Color.BLACK);
            g.drawString(String.format("%.0f", xv), px - 30, yBot + 40);
        }
        g.setColor(Color.BLACK);
        g.drawRect(x1, yTop, x2 - x1, yBot - yTop);
        g.drawString("time (ms)", (x1 + x2) / 2 - 60, yBot + 85);
        Graphics2D rot = (Graphics2D) g.create();
        rot.rotate(-Math.PI / 2);
        rot.drawString("queue (packets)", -(yTop + yBot) / 2 - 100, x1 - 95);
        rot.dispose();
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 32));
        g.drawString(title, x1, 55);

        // instantaneous queue (step line), then average, then drops on top
        g.setClip(x1, yTop, x2 - x1, yBot - yTop);
        g.setColor(INSTANT);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(path(queue, sc, true));
        if (!isDropTail) {
            g.setColor(AVERAGE);
            g.setStroke(new BasicStroke(4f));
            g.draw(path(average, sc, false));
        }
        int[] dropCount = new int[3];
        g.setStroke(new BasicStroke(3f));
        for (double[] d : drops) {
            int px = sc.x(d[0]), py = sc.y(d[1]), k = (int) d[2];
            dropCount[k]++;
            g.setColor(DROP_COLOR[k]);
            g.drawLine(px - 7, py - 7, px + 7, py + 7);
            g.drawLine(px - 7, py + 7, px + 7, py - 7);
        }
        g.setClip(null);

        // legend
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 26));
        int lx = x1 + 500;
        lx = legend(g, lx, 50, INSTANT, "instantaneous queue", false);
        if (!isDropTail) lx = legend(g, lx, 50, AVERAGE, "average queue", false);
        for (int k = 0; k < 3; k++)
            if (dropCount[k] > 0) lx = legend(g, lx, 50, DROP_COLOR[k], DROP_NAME[k] + " (" + dropCount[k] + ")", true);

        g.dispose();
        if (out.getParent() != null) Files.createDirectories(out.getParent());
        ImageIO.write(img, "png", out.toFile());
    }

    /** Plots each source's congestion window over time (one coloured line per flow) from cwnd.csv. */
    public static void createCwndPlot(Path cwndCsv, Path out, String title, double fromMs, double toMs, double yMax) throws IOException {
        Map<Integer, List<double[]>> flows = new TreeMap<>();
        try (BufferedReader br = Files.newBufferedReader(cwndCsv)) {
            br.readLine(); // header
            String line;
            while ((line = br.readLine()) != null) {
                String[] v = line.split(",");
                double t = Double.parseDouble(v[0]);
                if (t >= fromMs && t <= toMs)
                    flows.computeIfAbsent(Integer.parseInt(v[1]), k -> new ArrayList<>()).add(new double[] {t, Double.parseDouble(v[2])});
            }
        }

        BufferedImage img = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        int x1 = LEFT, x2 = WIDTH - RIGHT, yTop = TOP, yBot = HEIGHT - BOTTOM;
        Scale sc = new Scale(fromMs, toMs, x1, x2, yMax, yTop, yBot);

        // grid, ticks and labels (same as the queue plot, y in steps of 16 up to the 64-packet max window)
        g.setStroke(new BasicStroke(1f));
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 26));
        for (double yv = 0; yv <= yMax + 1e-9; yv += 16) {
            int py = sc.y(yv);
            g.setColor(new Color(225, 225, 225));
            g.drawLine(x1, py, x2, py);
            g.setColor(Color.BLACK);
            g.drawString(String.format("%.0f", yv), x1 - 70, py + 9);
        }
        for (int k = 0; k <= 5; k++) {
            double xv = fromMs + (toMs - fromMs) * k / 5;
            int px = sc.x(xv);
            g.setColor(new Color(225, 225, 225));
            g.drawLine(px, yTop, px, yBot);
            g.setColor(Color.BLACK);
            g.drawString(String.format("%.0f", xv), px - 30, yBot + 40);
        }
        g.setColor(Color.BLACK);
        g.drawRect(x1, yTop, x2 - x1, yBot - yTop);
        g.drawString("time (ms)", (x1 + x2) / 2 - 60, yBot + 85);
        Graphics2D rot = (Graphics2D) g.create();
        rot.rotate(-Math.PI / 2);
        rot.drawString("congestion window (packets)", -(yTop + yBot) / 2 - 170, x1 - 95);
        rot.dispose();
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 32));
        g.drawString(title, x1, 55);
        int lx = x1 + g.getFontMetrics().stringWidth(title) + 80; // legend starts after the title

        // one step line per flow
        g.setClip(x1, yTop, x2 - x1, yBot - yTop);
        g.setStroke(new BasicStroke(2f));
        for (Map.Entry<Integer, List<double[]>> f : flows.entrySet()) {
            g.setColor(FLOW_COLOR[f.getKey() % FLOW_COLOR.length]);
            g.draw(path(f.getValue(), sc, true));
        }
        g.setClip(null);

        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 26));
        for (int id : flows.keySet())
            lx = legend(g, lx, 50, FLOW_COLOR[id % FLOW_COLOR.length], "source " + id, false);

        g.dispose();
        if (out.getParent() != null) Files.createDirectories(out.getParent());
        ImageIO.write(img, "png", out.toFile());
    }

    private void readTrace(double fromMs, double toMs) throws IOException {
        queue.clear(); average.clear(); drops.clear();
        isDropTail = true;

        try (BufferedReader br = Files.newBufferedReader(tracePath)) {
            br.readLine(); // header
            String line;

            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                double timeMs = Double.parseDouble(values[0]);
                if (timeMs > toMs) break;
                if (timeMs < fromMs) continue;

                if(values[1].equals("ARRIVAL")) {
                    int qLength = Integer.parseInt(values[4]);  // queue length seen before this packet
                    double avg = Double.parseDouble(values[5]);
                    boolean admit = values[7].equals("ADMIT");
                    average.add(new double[] {timeMs, avg});

                    if (Math.abs(avg - (admit ? qLength + 1 : qLength)) > 1e-9){
                        isDropTail = false;
                    }
                    if (admit) queue.add(new double[] {timeMs, qLength + 1});
                    else drops.add(new double[] {timeMs, qLength, values[7].equals("RAND_DROP") ? 0 : values[7].equals("FORCED_DROP") ? 1 : 2});

                } else if (values[1].equals("DEPARTURE")) {
                    queue.add(new double[] {timeMs, Integer.parseInt(values[4])}); // queue length after the pop

                }
            }
        }
    }

    private static int legend(Graphics2D g, int x, int y, Color c, String text, boolean cross) {
            g.setColor(c);
            g.setStroke(new BasicStroke(cross ? 3f : 4f));
            if (cross) { g.drawLine(x + 8, y - 16, x + 24, y); g.drawLine(x + 8, y, x + 24, y - 16); }
            else g.drawLine(x, y - 8, x + 32, y - 8);
            g.setColor(Color.BLACK);
            g.drawString(text, x + 42, y);
            return x + 42 + g.getFontMetrics().stringWidth(text) + 50;
        }

        /** Polyline through the points; step=true holds each value until the next event. */
        private static Path2D path(List<double[]> pts, Scale sc, boolean step) {
            Path2D p = new Path2D.Double();
            double prevY = 0;
            for (int i = 0; i < pts.size(); i++) {
                double x = sc.xd(pts.get(i)[0]), y = sc.yd(pts.get(i)[1]);
                if (i == 0) p.moveTo(x, y);
                else {
                    if (step) p.lineTo(x, prevY);
                    p.lineTo(x, y);
                }
                prevY = y;
            }
            return p;
        }

        private record Scale(double from, double to, int x1, int x2, double yMax, int yTop, int yBot) {
            double xd(double t) { return x1 + (t - from) / (to - from) * (x2 - x1); }
            double yd(double q) { return yBot - Math.min(q, yMax) / yMax * (yBot - yTop); }
            int x(double t) { return (int) Math.round(xd(t)); }
            int y(double q) { return (int) Math.round(yd(q)); }
        }
}
