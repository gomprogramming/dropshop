// controller of the screen where the admin manages all the orders
// it loads the orders, gets the customer name of each one and moves an order to its next
// status (pending -> sent to supplier -> shipped -> delivered)
// if the order can't advance anymore (already delivered or cancelled) the model throws an
// exception and here we just catch it and tell the view to show the error
// no lanterna here, only the AdminOrdersView interface, so the logic stays separated from the view
package dropshop.controller;

import dropshop.model.ShopModel;
import dropshop.model.entities.Order;

public class AdminOrdersController {
    private final ShopModel model;
    private AdminOrdersView view;

    public AdminOrdersController(ShopModel model) {
        this.model = model;
    }

    public void setView(AdminOrdersView view) {
        this.view = view;
    }

    public void loadOrders() {
        view.showOrders(model.getAllOrders());
    }

    public void advance(int orderId) {
        try {
            model.advanceOrder(orderId);
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.showError(e.getMessage());
        }
    }

    public String getCustomerName(Order order) {
        return model.getUsernameOf(order.getUserId());
    }

    public void back() {
        view.goBack();
    }
}