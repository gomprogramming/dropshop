//"my orders" (swing version of OrdersWindow), a modal dialog on top of the catalog
// a table with number, date, items, total and status, the newest first. enter, double click or
// "Details" show the details of the order, and X / delete / "Cancel order" cancel it after confirming
//"Cancel order" is only enabled when the selected order is still pending
//implements OrdersView and ModelListener, so when the orders change only the rows that changed are
// repainted (for example the status after cancelling)
package dropshop.view.gui;

import dropshop.controller.OrdersController;
import dropshop.controller.OrdersView;
import dropshop.model.ModelListener;
import dropshop.model.entities.Order;
import dropshop.model.entities.OrderLine;
import dropshop.model.entities.OrderStatus;
import dropshop.view.Texts;
import dropshop.view.gui.tables.OrdersTableModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class OrdersDialog extends JDialog implements OrdersView, ModelListener {

    private final OrdersController controller;

    private final OrdersTableModel tableModel = new OrdersTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel lblInfo = new JLabel();
    private final JButton btnDetails;
    private final JButton btnCancel;

    public OrdersDialog(Window owner, OrdersController controller) {
        super(owner, "DropShop - My orders", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.back();
            }
        });

        Ui.setupTable(table, this::showDetailsOfSelected);
        table.getColumnModel().getColumn(1).setPreferredWidth(Ui.px(150));
        table.getColumnModel().getColumn(table.getColumnCount() - 1).setPreferredWidth(Ui.px(140));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(Ui.gap(10, 10, 0, 10));

        btnDetails = Ui.button("Details", 'D', "See the products of the order (Enter / double click)",
                this::showDetailsOfSelected);
        btnCancel = Ui.button("Cancel order", 'C', "Cancel the selected order, only if it's pending (X / Delete)",
                this::confirmCancelSelected);
        JButton btnBack = Ui.button("Back", 'B', "Back to the catalog (Esc)", controller::back);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setBorder(Ui.gap(8, 12, 8, 4));
        actions.add(lblInfo, BorderLayout.WEST);
        actions.add(Ui.buttonRow(btnDetails, btnCancel, btnBack), BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(actions, BorderLayout.CENTER);
        bottom.add(Ui.helpLine("Enter / double click: details · X / Delete: cancel order · Esc: back"),
                BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout());
        root.add(scroll, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        Ui.bindKey(this, "X", this::confirmCancelSelected);
        Ui.bindKey(this, "DELETE", this::confirmCancelSelected);
        Ui.bindKey(this, "ESCAPE", controller::back);

        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        tableModel.addTableModelListener(e -> updateButtons());
        Ui.focusOnOpen(this, table);

        setSize(Ui.size(680, 400));
        setMinimumSize(Ui.size(560, 300));
        setLocationRelativeTo(owner);
    }

    private Order selectedOrder() {
        return tableModel.getRow(table.getSelectedRow());
    }

    private void updateButtons() {
        Order o = selectedOrder();
        btnDetails.setEnabled(o != null);
        btnCancel.setEnabled(o != null && o.getStatus() == OrderStatus.PENDING);
    }

    private void showDetailsOfSelected() {
        Order o = selectedOrder();
        if (o == null) return;

        StringBuilder text = new StringBuilder();
        for (OrderLine line : o.getOrderLines()) {
            text.append(String.format("%d x %-22s %8.2f €%n",
                    line.getQuantity(), line.getProductName(), line.billingAmount()));
        }
        text.append(String.format("%nTotal: %.2f €%n", o.getTotalBillingAmount()));
        text.append("Status: ").append(Texts.status(o.getStatus())).append("\n");
        text.append("Ship to: ").append(o.getShippingAddress());

        Ui.showText(this, "Order #" + o.getId(), text.toString());
    }

    private void confirmCancelSelected() {
        Order o = selectedOrder();
        if (o == null || !btnCancel.isEnabled()) return;
        if (Ui.confirm(this, "Cancel order", "Cancel order #" + o.getId() + "?")) {
            controller.cancel(o.getId());
        }
    }

    @Override
    public void showOrders(List<Order> orders) {
        Ui.showRows(table, tableModel, orders);
        lblInfo.setText(orders.isEmpty()
                ? "You have no orders yet."
                : orders.size() + " order(s)");
        updateButtons();
    }

    @Override
    public void showMessage(String message) {
        Ui.info(this, "Info", message);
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
