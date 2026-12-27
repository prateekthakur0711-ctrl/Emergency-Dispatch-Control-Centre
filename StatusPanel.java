import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

public class StatusPanel extends JPanel {
    private int available;
    private int busy;
    private int open;

    public StatusPanel() {
        setPreferredSize(new Dimension(700, 110));
        setBackground(Color.WHITE);
    }

    public void setValues(int available, int busy, int open) {
        this.available = available;
        this.busy = busy;
        this.open = open;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        int maximum = Math.max(1, Math.max(available, Math.max(busy, open)));
        drawBar(g, "Available Units", available, 15, Color.GREEN, maximum);
        drawBar(g, "Busy Units", busy, 45, Color.ORANGE, maximum);
        drawBar(g, "Open Incidents", open, 75, Color.BLUE, maximum);
    }

    private void drawBar(Graphics2D g, String label, int value, int y, Color color, int maximum) {
        g.setColor(Color.BLACK);
        g.drawString(label + ": " + value, 10, y + 13);
        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(160, y, 250, 18);
        int width = 250 * value / maximum;
        g.setColor(color);
        g.fillRect(160, y, width, 18);
    }
}