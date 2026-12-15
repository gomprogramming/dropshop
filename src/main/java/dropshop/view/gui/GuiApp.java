// this part handles the navigation between the windows of the graphic interface (swing)
//it's the same idea as TextApp: each show...() method builds one screen, it creates its controller
// and its window, connects them, registers the window as a ModelListener, loads the data and shows
//it, and when the window is closed (WindowListener) it's removed from the model
// the login, the catalog and the admin menu are JFrames, and the rest are modal JDialogs on top of
//the window that opens them, so going back works like the stacked windows of the text mode
// all the swing code runs on the event dispatch thread (EDT)
//it also handles the switch to the text mode at runtime (project 2 extra): Main waits in run()
//until the user exits or asks for the text mode, and the windows are hidden meanwhile
package dropshop.view.gui;

import dropshop.controller.AdminMenuController;
import dropshop.controller.AdminOrdersController;
import dropshop.controller.CartController;
import dropshop.controller.CatalogController;
import dropshop.controller.LoginController;
import dropshop.controller.OrdersController;
import dropshop.controller.ProductsController;
import dropshop.controller.StatisticsController;
import dropshop.controller.SuppliersController;
import dropshop.model.ModelListener;
import dropshop.model.ShopModel;
import dropshop.model.entities.User;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class GuiApp {
    private final ShopModel model;

    // what the user asked for, read by run(): true = switch to the text mode, false = exit
    private final BlockingQueue<Boolean> requests = new LinkedBlockingQueue<>();

    private LoginFrame loginFrame;
    private JFrame areaFrame;    // catalog or admin menu of the user that is logged in
    private User areaUser;       // the user that areaFrame belongs to

    public GuiApp(ShopModel model) {
        this.model = model;
    }

    // called from Main (not from the EDT): shows the graphic mode on the screen that matches the
    // session and waits until the user exits (returns false) or asks for the text mode (returns true)
    public boolean run() throws InterruptedException {
        SwingUtilities.invokeLater(this::showForSession);
        return requests.take();
    }

    // closes every swing window so the program can end (only if the graphic mode was used)
    public void close() throws Exception {
        if (loginFrame == null) return;
        SwingUtilities.invokeAndWait(() -> {
            for (Window w : Window.getWindows()) w.dispose();
        });
    }

    private void showForSession() {
        if (loginFrame == null) {
            // first time: modern look (flatlaf) before creating any window
            FlatLightLaf.setup();
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
            UIManager.put("Component.focusWidth", 1);

            LoginController controller = new LoginController(model);
            loginFrame = new LoginFrame(controller, this);
            controller.setView(loginFrame);
            loginFrame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    requests.add(false);
                }
            });
        }

        // the session could have changed in the text mode (log out, another user...)
        User user = model.getCurrentUser();
        if (areaFrame != null && user != areaUser) {
            JFrame old = areaFrame;
            areaFrame = null;
            areaUser = null;
            old.dispose();
        }

        if (areaFrame != null) {
            // same session: the hidden window comes back listening again and with the current data
            if (areaFrame instanceof CatalogFrame catalog) {
                model.addListener(catalog);
                catalog.refreshAll();
            }
            areaFrame.setVisible(true);
        } else if (user == null) {
            loginFrame.setVisible(true);
            loginFrame.reset();
        } else if (user.isAdmin()) {
            showAdminMenu();
        } else {
            showCatalog();
        }
    }

    // View > Switch to text mode (F12) in the login, the catalog or the admin menu
    // the windows are hidden and stop listening to the model, so the text mode (that runs on another
    // thread) never touches a swing window; when the user comes back they are refreshed
    public void switchToText() {
        if (areaFrame instanceof ModelListener listener) model.removeListener(listener);
        if (areaFrame != null) areaFrame.setVisible(false);
        loginFrame.setVisible(false);
        requests.add(true);
    }

    public void showCatalog() {
        CatalogController controller = new CatalogController(model);
        CatalogFrame window = new CatalogFrame(controller, this);
        controller.setView(window);
        model.addListener(window);
        controller.loadInitial();
        showArea(window);
    }

    public void showAdminMenu() {
        AdminMenuController controller = new AdminMenuController(model);
        AdminMenuFrame window = new AdminMenuFrame(controller, this);
        controller.setView(window);
        showArea(window);
    }

    public void showCart(Window owner) {
        CartController controller = new CartController(model);
        CartDialog window = new CartDialog(owner, controller);
        controller.setView(window);
        model.addListener(window);
        controller.loadItems();
        showModal(window);
    }

    public void showMyOrders(Window owner) {
        OrdersController controller = new OrdersController(model);
        OrdersDialog window = new OrdersDialog(owner, controller);
        controller.setView(window);
        model.addListener(window);
        controller.loadOrders();
        showModal(window);
    }

    public void showAdminOrders(Window owner) {
        AdminOrdersController controller = new AdminOrdersController(model);
        AdminOrdersDialog window = new AdminOrdersDialog(owner, controller);
        controller.setView(window);
        model.addListener(window);
        controller.loadOrders();
        showModal(window);
    }

    public void showProducts(Window owner) {
        ProductsController controller = new ProductsController(model);
        ProductsDialog window = new ProductsDialog(owner, controller);
        controller.setView(window);
        model.addListener(window);
        controller.loadProducts();
        showModal(window);
    }

    public void showSuppliers(Window owner) {
        SuppliersController controller = new SuppliersController(model);
        SuppliersDialog window = new SuppliersDialog(owner, controller);
        controller.setView(window);
        model.addListener(window);
        controller.loadSuppliers();
        showModal(window);
    }

    public void showStatistics(Window owner) {
        StatisticsController controller = new StatisticsController(model);
        StatisticsDialog window = new StatisticsDialog(owner, controller);
        controller.setView(window);
        model.addListener(window);
        controller.load();
        showModal(window);
    }

    // the catalog or the admin menu replace the login. when they are closed (log out) the window
    // stops listening to the model and the login comes back with the password empty
    private void showArea(JFrame window) {
        areaFrame = window;
        areaUser = model.getCurrentUser();
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (window instanceof ModelListener listener) model.removeListener(listener);
                if (areaFrame == window) {
                    areaFrame = null;
                    areaUser = null;
                    loginFrame.setVisible(true);
                    loginFrame.reset();
                }
            }
        });
        loginFrame.setVisible(false);
        window.setVisible(true);
    }

    // shows a modal dialog on top of the window that opened it (setVisible waits until it's closed)
    // and when it's closed it stops listening to the model
    private <W extends JDialog & ModelListener> void showModal(W window) {
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                model.removeListener(window);
            }
        });
        window.setVisible(true);
    }
}
