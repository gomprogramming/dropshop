// this part handles the navigation between the windows of the text interface
// each show...() method builds one screen: it creates its controller and its lanterna window,
// connects them and opens the window on top of the current one. esc closes it and you go back to
// the one below, so going back always works the same way
// while a window is open it's registered as a ModelListener so it hears the changes of the model,
// and it's removed when it closes
// lanterna is only used in this package (and in Main), that's how we keep the view separated
package dropshop.view;

import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.input.KeyType;

import dropshop.controller.AdminMenuController;
import dropshop.controller.AdminOrdersController;
import dropshop.controller.CartController;
import dropshop.controller.CatalogController;
import dropshop.controller.LoginController;
import dropshop.controller.OrdersController;
import dropshop.controller.ProductsController;
import dropshop.controller.StatisticsController;
import dropshop.controller.SuppliersController;
import dropshop.model.ShopModel;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

public class TextApp {
    private final ShopModel model;
    private final WindowBasedTextGUI gui;

    public TextApp(ShopModel model, WindowBasedTextGUI gui) {
        this.model = model;
        this.gui = gui;
    }

    public void start() {
        LoginController controller = new LoginController(model);
        LoginWindow window = new LoginWindow(controller, gui, this);
        controller.setView(window);
        gui.addWindowAndWait(window);
    }

    // project 2: used by Main to switch between the text and the graphic mode at runtime
    // it opens the screen that matches the session of the model (login, catalog or admin menu), so
    // the session and the cart are kept, and F12 closes every text window to go to the graphic mode
    // returns true if the user pressed F12, false if they exited as always
    public boolean startAtSession() {
        AtomicBoolean toGraphic = new AtomicBoolean(false);
        gui.addListener((textGUI, key) -> {
            if (key.getKeyType() != KeyType.F12) return false;
            toGraphic.set(true);
            for (Window w : new ArrayList<>(gui.getWindows())) w.close();
            return true;
        });
        if (model.isLoggedIn()) {
            if (model.getCurrentUser().isAdmin()) showAdminMenu();
            else showCatalog();
        }
        if (!toGraphic.get()) start();
        return toGraphic.get();
    }

    public void showCatalog() {
        CatalogController controller = new CatalogController(model);
        CatalogWindow window = new CatalogWindow(controller, gui, this);
        controller.setView(window);
        model.addListener(window);
        controller.loadInitial();
        gui.addWindowAndWait(window);
        model.removeListener(window);
    }
    public void showCart() {
        CartController controller = new CartController(model);
        CartWindow window = new CartWindow(controller, gui);
        controller.setView(window);
        model.addListener(window);
        controller.loadItems();
        gui.addWindowAndWait(window);
        model.removeListener(window);
    }
    public void showMyOrders() {
        OrdersController controller = new OrdersController(model);
        OrdersWindow window = new OrdersWindow(controller, gui);
        controller.setView(window);
        model.addListener(window);       controller.loadOrders();
        gui.addWindowAndWait(window);
        model.removeListener(window);
    }
    public void showAdminMenu() {
        AdminMenuController controller = new AdminMenuController(model);
        AdminMenuWindow window = new AdminMenuWindow(controller, gui, this);
        controller.setView(window);
        gui.addWindowAndWait(window);
    }

    public void showAdminOrders() {
        AdminOrdersController controller = new AdminOrdersController(model);
        AdminOrdersWindow window = new AdminOrdersWindow(controller, gui);
        controller.setView(window);
        model.addListener(window);
        controller.loadOrders();
        gui.addWindowAndWait(window);
        model.removeListener(window);
    }
    public void showStatistics() {
        StatisticsController controller = new StatisticsController(model);
        StatisticsWindow window = new StatisticsWindow(controller);
        controller.setView(window);
        model.addListener(window);
        controller.load();
        gui.addWindowAndWait(window);
        model.removeListener(window);
    }
    public void showProducts() {
        ProductsController controller = new ProductsController(model);
        ProductsWindow window = new ProductsWindow(controller, gui);
        controller.setView(window);
        model.addListener(window);
        controller.loadProducts();
        gui.addWindowAndWait(window);
        model.removeListener(window);
    }
    public void showSuppliers() {
        SuppliersController controller = new SuppliersController(model);
        SuppliersWindow window = new SuppliersWindow(controller, gui);
        controller.setView(window);
        model.addListener(window);
        controller.loadSuppliers();
        gui.addWindowAndWait(window);
        model.removeListener(window);
    }
}