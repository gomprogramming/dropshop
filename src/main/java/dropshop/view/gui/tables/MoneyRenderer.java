// cell renderer for prices and totals: right aligned and with two decimals, like "24.99 €"
// the tables use it for every Double column
package dropshop.view.gui.tables;

import javax.swing.table.DefaultTableCellRenderer;

public class MoneyRenderer extends DefaultTableCellRenderer {

    public MoneyRenderer() {
        setHorizontalAlignment(RIGHT);
    }

    @Override
    protected void setValue(Object value) {
        setText(value == null ? "" : String.format("%.2f €", (Double) value));
    }
}
