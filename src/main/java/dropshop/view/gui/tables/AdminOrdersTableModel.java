// rows of the orders screen of the admin: number, date, customer, items, total, profit and status
// the customer name comes from the controller, so it's given as a function
package dropshop.view.gui.tables;

import dropshop.model.entities.Order;
import dropshop.model.entities.OrderLine;
import dropshop.model.entities.OrderStatus;
import dropshop.view.Texts;

import java.util.function.Function;

public class AdminOrdersTableModel extends RowTableModel<Order> {

    private final Function<Order, String> customerName;

    public AdminOrdersTableModel(Function<Order, String> customerName) {
        super(new String[] {"Order", "Date", "Customer", "Items", "Total", "Profit", "Status"},
              new Class<?>[] {String.class, String.class, String.class, Integer.class,
                              Double.class, Double.class, OrderStatus.class});
        this.customerName = customerName;
    }

    @Override
    protected int idOf(Order o) {
        return o.getId();
    }

    @Override
    protected Object[] toRow(Order o) {
        int items = 0;
        for (OrderLine line : o.getOrderLines()) items += line.getQuantity();
        return new Object[] {"#" + o.getId(), o.getDate().format(Texts.DATE), customerName.apply(o), items,
                o.getTotalBillingAmount(), o.getTotalProfitAmount(), o.getStatus()};
    }
}
