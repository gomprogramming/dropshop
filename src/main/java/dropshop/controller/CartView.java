// interface with what CartController needs from the cart screen: show the lines and the
// total, show an error, confirm that the order was placed and go back
// CartWindow implements it with lanterna but the controller only knows this interface,
// so if we change the view for a graphical one in project 2 nothing else has to change
package dropshop.controller;

import java.util.List;

public interface CartView {
    void showItems(List<CartLine> lines, double total);
    void showError(String message);
    void showOrderPlaced(int orderId, double total);
    void goBack();
}