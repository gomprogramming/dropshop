// cell renderer for the status of an order: the same text as the text version ("Sent to supplier")
// plus a color for each status, so it can be seen at a glance but it doesn't depend only on the color
package dropshop.view.gui.tables;

import dropshop.model.entities.OrderStatus;
import dropshop.view.Texts;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

public class StatusRenderer extends DefaultTableCellRenderer {

    public static Color colorOf(OrderStatus status) {
        return switch (status) {
            case PENDING          -> new Color(0xB26A00);
            case SENT_TO_SUPPLIER -> new Color(0x1565C0);
            case SHIPPED          -> new Color(0x6A1B9A);
            case DELIVERED        -> new Color(0x2E7D32);
            case CANCELLED        -> new Color(0x757575);
        };
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        setForeground(null);   // setForeground() is remembered for the next cells, so it's cleared first
        OrderStatus status = (OrderStatus) value;
        super.getTableCellRendererComponent(table, Texts.status(status), isSelected, hasFocus, row, column);
        setFont(getFont().deriveFont(Font.BOLD));
        if (!isSelected) setForeground(colorOf(status));
        return this;
    }
}
