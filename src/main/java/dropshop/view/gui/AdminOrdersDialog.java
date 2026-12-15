//window where the admin manages all the orders (swing version of AdminOrdersWindow)
// it shows every order with the customer, items, total, profit and status, and how many are still
//pending. enter, double click or "Details" show the details, and A or "Advance" move the selected
// order to the next stage (pending -> sent to supplier -> shipped -> delivered) after confirming
//"Advance" is disabled for orders that are already delivered or cancelled
//implements AdminOrdersView and ModelListener, and when an order changes only its row is repainted
package dropshop.view.gui;

import dropshop.controller.AdminOrdersController;
import dropshop.controller.AdminOrdersView;
import dropshop.model.ModelListener;
import dropshop.model.entities.Order;
import dropshop.model.entities.OrderLine;
import dropshop.model.entities.OrderStatus;
import dropshop.view.Texts;
import dropshop.view.gui.tables.AdminOrdersTableModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class AdminOrdersDialog extends JDialog implements AdminOrdersView, ModelListener {

    private final AdminOrdersController controller;

    private final AdminOrdersTableModel tableModel;
    private final JTable table;
    private final JLabel lblInfo = new JLabel();
    private final JButton btnDetails;
    private final JButton btnAdvance;

    public AdminOrdersDialog(Window owner, AdminOrdersController controller) {
        super(owner, "DropShop - Manage orders", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.back();
            }
        });

        tableModel = new AdminOrdersTableModel(controller::getCustomerName);
        table = new JTable(tableModel);
        Ui.setupTable(table, this::showDetailsOfSelected);
        table.getColumnModel().getColumn(1).setPreferredWidth(Ui.px(150));
        table.getColumnModel().getColumn(table.getColumnCount() - 1).setPreferredWidth(Ui.px(140));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(Ui.gap(10, 10, 0, 10));

        btnDetails = Ui.button("Details", 'D', "See the products and the address (Enter / double click)",
                this::showDetailsOfSelected);
        btnAdvance = Ui.button("Advance", 'A', "Move the selected order to the next stage (A)",
                this::confirmAdvanceSelected);
        JButton btnBack = Ui.button("Back", 'B', "Back to the admin menu (Esc)", controller::back);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setBorder(Ui.gap(8, 12, 8, 4));
        actions.add(lblInfo, BorderLayout.WEST);
        actions.add(Ui.buttonRow(btnDetails, btnAdvance, btnBack), BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(actions, BorderLayout.CENTER);
        bottom.add(Ui.helpLine("Enter / double click: details · A: advance to next stage · Esc: back"),
                BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout());
        root.add(scroll, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        Ui.bindKey(this, "A", this::confirmAdvanceSelected);
        Ui.bindKey(this, "ESCAPE", controller::back);

        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        tableModel.addTableModelListener(e -> updateButtons());
        Ui.focusOnOpen(this, table);

        setSize(Ui.size(820, 440));
        setMinimumSize(Ui.size(680, 300));
        setLocationRelativeTo(owner);
    }

    private Order selectedOrder() {
        return tableModel.getRow(table.getSelectedRow());
    }

    private void updateButtons() {
        Order o = selectedOrder();
        btnDetails.setEnabled(o != null);
        btnAdvance.setEnabled(o != null && o.getStatus() != OrderStatus.DELIVERED
                && o.getStatus() != OrderStatus.CANCELLED);
    }

    private void confirmAdvanceSelected() {
        Order o = selectedOrder();
        if (o == null || !btnAdvance.isEnabled()) return;
        if (Ui.confirm(this, "Advance order", "Order #" + o.getId() + " is now: " + Texts.status(o.getStatus())
                + "\nMove it to the next stage?")) {
            controller.advance(o.getId());
        }
    }

    private void showDetailsOfSelected() {
        Order o = selectedOrder();
        if (o == null) return;

        StringBuilder text = new StringBuilder();
        text.append("Customer: ").append(controller.getCustomerName(o)).append("\n");
        text.append("Ship to:  ").append(o.getShippingAddress()).append("\n\n");
        for (OrderLine line : o.getOrderLines()) {
            text.append(String.format("%d x %-22s %8.2f €%n",
                    line.getQuantity(), line.getProductName(), line.billingAmount()));
        }
        text.append(String.format("%nTotal:   %.2f €%n", o.getTotalBillingAmount()));
        text.append(String.format("Profit:  %.2f €%n", o.getTotalProfitAmount()));
        text.append("Status:  ").append(Texts.status(o.getStatus()));

        Ui.showText(this, "Order #" + o.getId(), text.toString());
    }

    @Override
    public void showOrders(List<Order> orders) {
        Ui.showRows(table, tableModel, orders);

        int pending = 0;
        for (Order o : orders) {
            if (o.getStatus() == OrderStatus.PENDING) pending++;
        }
        lblInfo.setText(orders.isEmpty()
                ? "No orders yet."
                : orders.size() + " order(s) · " + pending + " pending to send to the supplier");
        updateButtons();
    }

    @Override
    public void showError(String message) {
        Ui.error(this, message);
    }

    @Override
    public void goBack() {
        dispose();
    }

    @Override
    public void ordersChanged() {
        controller.loadOrders();
    }

    @Override public void cartChanged(int itemCount, double total) { }
    @Override public void productsChanged() { }
    @Override public void suppliersChanged() { }
}
