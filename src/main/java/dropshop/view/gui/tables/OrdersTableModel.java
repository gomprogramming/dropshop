// rows of "my orders" (the orders of the customer): number, date, items, total and status
package dropshop.view.gui.tables;

import dropshop.model.entities.Order;
import dropshop.model.entities.OrderLine;
import dropshop.model.entities.OrderStatus;
import dropshop.view.Texts;

public class OrdersTableModel extends RowTableModel<Order> {

    public OrdersTableModel() {
        super(new String[] {"Order", "Date", "Items", "Total", "Status"},
              new Class<?>[] {String.class, String.class, Integer.class, Double.class, OrderStatus.class});
    }

    @Override
    protected int idOf(Order o) {
        return o.getId();
    }

    @Override
    protected Object[] toRow(Order o) {
        int items = 0;
        for (OrderLine line : o.getOrderLines()) items += line.getQuantity();
        return new Object[] {"#" + o.getId(), o.getDate().format(Texts.DATE), items,
                o.getTotalBillingAmount(), o.getStatus()};
    }
}
