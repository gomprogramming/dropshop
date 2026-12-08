// interface with what ProductsController needs from the products screen:
// show the products, show an error and go back
// ProductsWindow implements it with lanterna, same idea as the other views,
// the controller doesn't depend on the library we use for the interface
package dropshop.controller;

import dropshop.model.entities.Product;
import java.util.List;

public interface ProductsView {
    void showProducts(List<Product> products);
    void showError(String message);
    void goBack();
}