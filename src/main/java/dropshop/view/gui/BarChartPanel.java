//bar chart of the best sellers (the graphic version of the ascii chart of the text mode)
//it's drawn by hand with Graphics2D (antialiasing on): product name, bar and units sold, max 8
//when new data arrives the bars grow from 0 to their value in about 400 ms with a swing Timer, and
//if the data is the same as before nothing changes (so it doesn't animate again for nothing)
package dropshop.view.gui;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BarChartPanel extends JPanel {

    private static final int MAX_PRODUCTS = 8;
    private static final int DURATION_MS = 400;
    private static final Color BAR_COLOR = new Color(0x3D7FD8);

    private List<Map.Entry<String, Integer>> data = new ArrayList<>();
    private double progress = 1;
    private long start;
    private final Timer timer = new Timer(15, e -> step());

    public void setData(Map<String, Integer> unitsByProduct) {
        List<Map.Entry<String, Integer>> newData = new ArrayList<>();
        for (Map.Entry<String, Integer> e : unitsByProduct.entrySet()) {
            if (newData.size() == MAX_PRODUCTS) break;
            newData.add(Map.entry(e.getKey(), e.getValue()));
        }
        if (newData.equals(data)) return;

        data = newData;
        progress = 0;
        start = System.nanoTime();
        timer.restart();
        revalidate();
        repaint();
    }

    private void step() {
        double t = Math.min(1, (System.nanoTime() - start) / (DURATION_MS * 1_000_000.0));
        progress = 1 - Math.pow(1 - t, 3);   // ease out: fast at the start and slower at the end
        if (t >= 1) timer.stop();
        repaint();
    }

    // the sizes depend on the font, so the chart looks the same on any screen resolution
    private int rowHeight(FontMetrics fm) {
        return fm.getHeight() * 2;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        Insets in = getInsets();
        return new Dimension(fm.charWidth('m') * 40,
                (Math.max(data.size(), 2) + 1) * rowHeight(fm) + in.top + in.bottom);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        Insets in = getInsets();   // space of the titled border
        int padding = fm.getHeight() / 2;
        int rowHeight = rowHeight(fm);
        int barHeight = fm.getHeight();
        int left = in.left + padding;
        int right = getWidth() - in.right - padding;

        if (data.isEmpty()) {
            String text = "No sales yet.";
            g2.setColor(getForeground());
            g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, (getHeight() + in.top - in.bottom) / 2);
            g2.dispose();
            return;
        }

        int max = 1;
        int nameWidth = 0;
        for (Map.Entry<String, Integer> e : data) {
            max = Math.max(max, e.getValue());
            nameWidth = Math.max(nameWidth, fm.stringWidth(e.getKey()));
        }
        int barX = left + nameWidth + padding;
        int barSpace = Math.max(0, right - barX - fm.stringWidth(String.valueOf(max)) - padding);

        for (int i = 0; i < data.size(); i++) {
            String name = data.get(i).getKey();
            int units = data.get(i).getValue();
            int y = in.top + padding + i * rowHeight;
            int textY = y + (rowHeight + fm.getAscent() - fm.getDescent()) / 2;
            int width = (int) Math.round(barSpace * (units / (double) max) * progress);

            g2.setColor(getForeground());
            g2.drawString(name, left, textY);
            g2.setColor(BAR_COLOR);
            g2.fillRoundRect(barX, y + (rowHeight - barHeight) / 2, Math.max(width, 2), barHeight,
                    barHeight / 3, barHeight / 3);
            g2.setColor(getForeground());
            g2.drawString(String.valueOf(units), barX + width + padding / 2, textY);
        }
        g2.dispose();
    }
}
