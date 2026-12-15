// the cart of the customer (swing version of CartWindow), a modal dialog on top of the catalog
//a table with each product, quantity, unit price and subtotal, and the total below
// + and - (or the buttons) change the quantity, delete removes a line and "Place order" asks yes/no
//before buying. "Place order" is the default button and it's disabled while the cart is empty
//implements CartView (for the controller) and ModelListener (to know when the cart changes), and
//every time the cart changes only the rows that changed and the total label are updated
package dropshop.view.gui;

import dropshop.controller.CartController;
import dropshop.controller.CartLine;
import dropshop.controller.CartView;
import dropshop.model.ModelListener;
import dropshop.view.gui.tables.CartTableModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class CartDialog extends JDialog implements CartView, ModelListener {

    private final CartController controller;

    private final CartTableModel tableModel = new CartTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel lblTotal = new JLabel();
    private final JButton btnIncrease;
    private final JButton btnDecrease;
    private final JButton btnRemove;
    private final JButton btnOrder;

    private double currentTotal = 0;

    public CartDialog(Window owner, CartController controller) {
        super(owner, "DropShop - Cart", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.back();
            }
        });

        Ui.setupTable(table, null);
        table.getColumnModel().getColumn(0).setPreferredWidth(Ui.px(220));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(Ui.gap(10, 10, 0, 10));

        btnIncrease = Ui.button("Increase", 'I', "One more unit of the selected product (+)", this::increaseSelected);
        btnDecrease = Ui.button("Decrease", 'D', "One unit less of the selected product (-)", this::decreaseSelected);
        btnRemove = Ui.button("Remove", 'R', "Remove the selected product from the cart (Delete)", this::removeSelected);
        btnOrder = Ui.button("Place order", 'P', "Buy everything in the cart (Enter)", this::confirmOrder);
        JButton btnBack = Ui.button("Back", 'B', "Back to the catalog (Esc)", controller::back);

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, lblTotal.getFont().getSize() + 2f));
        JPanel actions = new JPanel(new BorderLayout());
        actions.setBorder(Ui.gap(8, 12, 8, 4));
        actions.add(lblTotal, BorderLayout.WEST);
        actions.add(Ui.buttonRow(btnIncrease, btnDecrease, btnRemove, btnOrder, btnBack), BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(actions, BorderLayout.CENTER);
        bottom.add(Ui.helpLine("+ / -: change quantity · Delete: remove · Enter: place order · Esc: back"),
                BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout());
        root.add(scroll, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(btnOrder);
        Ui.bindKey(this, "typed +", this::increaseSelected);
        Ui.bindKey(this, "typed -", this::decreaseSelected);
        Ui.bindKey(this, "DELETE", this::removeSelected);
        Ui.bindKey(this, "ESCAPE", controller::back);

        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        Ui.focusOnOpen(this, table);

        setSize(Ui.size(720, 400));
        setMinimumSize(Ui.size(640, 300));
        setLocationRelativeTo(owner);
    }

    private CartLine selectedLine() {
        return tableModel.getRow(table.getSelectedRow());
    }

    private void increaseSelected() {
        CartLine line = selectedLine();
        if (line != null) controller.increase(line.productId());
    }

    private void decreaseSelected() {
        CartLine line = selectedLine();
        if (line != null) controller.decrease(line.productId());
    }

    private void removeSelected() {
        CartLine line = selectedLine();
        if (line != null) controller.remove(line.productId());
    }

    private void confirmOrder() {
        if (tableModel.getRowCount() == 0) return;
        if (Ui.confirm(this, "Confirm order", String.format("Place order for %.2f €?", currentTotal))) {
            controller.placeOrder();
        }
    }

    private void updateButtons() {
        boolean selected = selectedLine() != null;
        btnIncrease.setEnabled(selected);
        btnDecrease.setEnabled(selected);
        btnRemove.setEnabled(selected);
        btnOrder.setEnabled(tableModel.getRowCount() > 0);
    }

    @Override
    public void showItems(List<CartLine> lines, double total) {
        Ui.showRows(table, tableModel, lines);
        currentTotal = total;
        lblTotal.setText(lines.isEmpty()
                ? "Your cart is empty"
                : String.format("Total: %.2f €", total));
        updateButtons();
    }

    @Override
    public void showError(String message) {
        Ui.error(this, message);
    }

    @Override
    public void showOrderPlaced(int orderId, double total) {
        Ui.info(this, "Order placed",
                String.format("Order #%d placed for %.2f €.%nThe supplier will ship it soon.", orderId, total));
        dispose();
    }

    @Override
    public void goBack() {
        dispose();
    }

    @Override
    public void cartChanged(int itemCount, double total) {
        controller.loadItems();
    }

    @Override public void productsChanged() { }
    @Override public void ordersChanged() { }
    @Override public void suppliersChanged() { }
}
