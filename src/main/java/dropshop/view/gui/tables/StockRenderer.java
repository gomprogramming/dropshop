// cell renderer for the stock: right aligned and highlighted when it's low (orange) or zero (red)
// it also writes "low" or "out of stock" next to the number, so it doesn't depend only on the color
package dropshop.view.gui.tables;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

public class StockRenderer extends DefaultTableCellRenderer {

    public static final int LOW_STOCK = 10;

    private static final Color LOW_COLOR = new Color(0xB26A00);
    private static final Color OUT_COLOR = new Color(0xC62828);

    public StockRenderer() {
        setHorizontalAlignment(RIGHT);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        setForeground(null);   // setForeground() is remembered for the next cells, so it's cleared first
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        int stock = (Integer) value;
        if (stock == 0) {
            setText("out of stock   0");
        } else if (stock < LOW_STOCK) {
            setText("low   " + stock);
        }
        if (stock < LOW_STOCK) {
            setFont(getFont().deriveFont(Font.BOLD));
            if (!isSelected) setForeground(stock == 0 ? OUT_COLOR : LOW_COLOR);
        }
        return this;
    }
}
