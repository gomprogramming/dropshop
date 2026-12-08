// interface with what AdminOrdersController needs from the orders screen:
// show the orders, show an error and go back
// AdminOrdersWindow implements it with lanterna but the controller doesn't know that,
// so the view can be replaced (project 2) without changing the controller or the model
package dropshop.controller;

import dropshop.model.entities.Order;
import java.util.List;

public interface AdminOrdersView {
    void showOrders(List<Order> orders);
    void showError(String message);
    void goBack();
}