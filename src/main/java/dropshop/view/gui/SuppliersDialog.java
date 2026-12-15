//list of suppliers for the admin (swing version of SuppliersWindow)
//a table with the name, email, address and shipping days of each one, and N or "New supplier"
// open the form to add one
//implements SuppliersView and ModelListener, so the table refreshes when the suppliers change
package dropshop.view.gui;

import dropshop.controller.SuppliersController;
import dropshop.controller.SuppliersView;
import dropshop.model.ModelListener;
import dropshop.model.entities.Supplier;
import dropshop.view.gui.tables.SuppliersTableModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
public class SuppliersDialog extends JDialog implements SuppliersView, ModelListener {

    private final SuppliersController controller;

    private final SuppliersTableModel tableModel = new SuppliersTableModel();
    private final JTable table = new JTable(tableModel);

    public SuppliersDialog(Window owner, SuppliersController controller) {
        super(owner, "DropShop - Suppliers", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.back();
            }
        });

        Ui.setupTable(table, null);
        table.getColumnModel().getColumn(0).setMaxWidth(Ui.px(50));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(Ui.gap(10, 10, 0, 10));

        JButton btnNew = Ui.button("New supplier", 'N', "Add a new supplier (N)", this::newSupplier);
        JButton btnBack = Ui.button("Back", 'B', "Back to the admin menu (Esc)", controller::back);

        JPanel buttons = Ui.buttonRow(btnNew, btnBack);
        buttons.setBorder(Ui.gap(8, 4, 8, 4));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.CENTER);
        bottom.add(Ui.helpLine("N: new supplier · Esc: back"), BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout());
        root.add(scroll, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        Ui.bindKey(this, "N", this::newSupplier);
        Ui.bindKey(this, "ESCAPE", controller::back);
        Ui.focusOnOpen(this, table);

        setSize(Ui.size(760, 380));
        setMinimumSize(Ui.size(600, 280));
        setLocationRelativeTo(owner);
    }

    private void newSupplier() {
        boolean saved = FormDialog.show(this, "New supplier",
                new String[] {"Name", "Email", "Address", "Shipping days"},
                v -> controller.addSupplier(v[0], v[1], v[2], v[3]));
        if (saved) {
            int last = tableModel.getRowCount() - 1;
            table.setRowSelectionInterval(last, last);
            table.scrollRectToVisible(table.getCellRect(last, 0, true));
        }
    }

    @Override
    public void showSuppliers(List<Supplier> suppliers) {
        Ui.showRows(table, tableModel, suppliers);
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
    public void suppliersChanged() {
        controller.loadSuppliers();
    }

    @Override public void productsChanged() { }
    @Override public void cartChanged(int itemCount, double total) { }
    @Override public void ordersChanged() { }
}
