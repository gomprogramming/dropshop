// interface with what CatalogController needs from the catalog screen: show the categories
// and the products, show an error and go back to the login
// CatalogWindow implements it with lanterna, the controller doesn't care how it's drawn,
// that's the idea of having the view separated so it can be replaced later
package dropshop.controller;

import dropshop.model.entities.Product;
import java.util.List;

public interface CatalogView {
    void showCategories(List<String> categories);
    void showProducts(List<Product> products);
    void showError(String message);
    void goBackToLogin();
}