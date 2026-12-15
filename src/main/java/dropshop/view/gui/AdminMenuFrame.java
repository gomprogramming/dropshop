// main menu of the admin (swing version of AdminMenuWindow)
//one big button per option: manage orders, products & stock, suppliers, statistics and log out.
//like the list of the text version you can move with the arrows and open with enter, and the menu
//bar has the same options with ctrl+1..4. esc (or closing the window) logs out
//each option opens its dialog through GuiApp
//implements AdminMenuView
package dropshop.view.gui;

import dropshop.controller.AdminMenuController;
import dropshop.controller.AdminMenuView;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class AdminMenuFrame extends JFrame implements AdminMenuView {
    public AdminMenuFrame(AdminMenuController controller, GuiApp app) {
        super("DropShop - Admin");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.logout();
            }
        });

        JLabel lblUser = new JLabel("Logged in as " + controller.getUsername() + " (admin)", SwingConstants.CENTER);
        lblUser.setFont(lblUser.getFont().deriveFont(Font.BOLD, lblUser.getFont().getSize() + 2f));

        JButton[] options = {
            Ui.button("Manage orders", 'M', "Advance orders and see their details (Ctrl+1)", () -> app.showAdminOrders(this)),
            Ui.button("Products & stock", 'P', "Change prices and stock, add products (Ctrl+2)", () -> app.showProducts(this)),
            Ui.button("Suppliers", 'S', "See and add suppliers (Ctrl+3)", () -> app.showSuppliers(this)),
            Ui.button("Statistics", 'T', "Revenue, orders by status and best sellers (Ctrl+4)", () -> app.showStatistics(this)),
            Ui.button("Log out", 'L', "Log out and go back to the login (Esc)", controller::logout)
        };

        JPanel menu = new JPanel(new GridLayout(0, 1, 0, Ui.px(8)));
        for (JButton option : options) {
            // enter presses the focused option, like in the list of the text version
            option.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "pressed");
            option.getInputMap().put(KeyStroke.getKeyStroke("released ENTER"), "released");
            menu.add(option);
        }
        menu.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("DOWN"), "next");
        menu.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("UP"), "previous");
        menu.getActionMap().put("next", Ui.action(
                () -> KeyboardFocusManager.getCurrentKeyboardFocusManager().focusNextComponent()));
        menu.getActionMap().put("previous", Ui.action(
                () -> KeyboardFocusManager.getCurrentKeyboardFocusManager().focusPreviousComponent()));

        JPanel center = new JPanel(new BorderLayout(0, Ui.px(16)));
        center.setBorder(Ui.gap(20, 40, 20, 40));
        center.add(lblUser, BorderLayout.NORTH);
        center.add(menu, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.add(center, BorderLayout.CENTER);
        root.add(Ui.helpLine("Arrows / Tab: move · Enter: open · Ctrl+1..4: open directly · "
                + "F12: text mode · Esc: log out"), BorderLayout.SOUTH);
        setContentPane(root);

        JMenu admin = new JMenu("Admin");
        admin.setMnemonic('A');
        admin.add(Ui.menuItem("Manage orders", 'M', "ctrl 1", () -> app.showAdminOrders(this)));
        admin.add(Ui.menuItem("Products & stock", 'P', "ctrl 2", () -> app.showProducts(this)));
        admin.add(Ui.menuItem("Suppliers", 'S', "ctrl 3", () -> app.showSuppliers(this)));
        admin.add(Ui.menuItem("Statistics", 'T', "ctrl 4", () -> app.showStatistics(this)));
        admin.addSeparator();
        admin.add(Ui.menuItem("Log out", 'L', "ESCAPE", controller::logout));
        JMenu view = new JMenu("View");
        view.setMnemonic('V');
        view.add(Ui.menuItem("Switch to text mode", 'T', "F12", app::switchToText));
        JMenuBar bar = new JMenuBar();
        bar.add(admin);
        bar.add(view);
        setJMenuBar(bar);

        Ui.focusOnOpen(this, options[0]);

        pack();
        setMinimumSize(new Dimension(Math.max(getWidth(), Ui.px(520)), getHeight()));
        setLocationRelativeTo(null);
    }
    @Override
    public void goBackToLogin() {
        dispose();
    }
}
