// interface with what SuppliersController needs from the suppliers screen:
// show the suppliers, show an error and go back
// SuppliersWindow implements it, so the view can change without touching the controller
package dropshop.controller;

import dropshop.model.entities.Supplier;
import java.util.List;

public interface SuppliersView {
    void showSuppliers(List<Supplier> suppliers);
    void showError(String message);
    void goBack();
}