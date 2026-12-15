// products and stock screen of the admin (swing version of ProductsWindow)
// a table with id, name, category, cost, price, stock and units sold. P changes the price, S (or
//enter / double click) the stock and N opens the form of a new product; the buttons do the same
// if a new price or stock is wrong the error is shown and the input dialog opens again with what
// was typed. the numbers are checked by the controller and the rules by the model, not here
//implements ProductsView and ModelListener: when the products change only the rows that changed
// are repainted and the selected row stays selected
package dropshop.view.gui;

import dropshop.controller.ProductsController;
import dropshop.controller.ProductsView;
import dropshop.model.ModelListener;
import dropshop.model.entities.Product;
import dropshop.view.gui.tables.ProductsTableModel;
import dropshop.view.gui.tables.StockRenderer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class ProductsDialog extends JDialog implements ProductsView, ModelListener {

    private final ProductsController controller;

    private final ProductsTableModel tableModel = new ProductsTableModel();
    private final JTable table = new JTable(tableModel);
    private final JButton btnPrice;
    private final JButton btnStock;

    public ProductsDialog(Window owner, ProductsController controller) {
        super(owner, "DropShop - Products & stock", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.back();
            }
        });

        Ui.setupTable(table, this::changeStockOfSelected);
        table.getColumnModel().getColumn(ProductsTableModel.STOCK_COLUMN).setCellRenderer(new StockRenderer());
        table.getColumnModel().getColumn(ProductsTableModel.STOCK_COLUMN).setPreferredWidth(Ui.px(150));
        table.getColumnModel().getColumn(0).setMaxWidth(Ui.px(50));
        table.getColumnModel().getColumn(1).setPreferredWidth(Ui.px(200));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(Ui.gap(10, 10, 0, 10));

        btnPrice = Ui.button("Change price", 'P', "Change the price of the selected product (P)", this::changePriceOfSelected);
        btnStock = Ui.button("Change stock", 'S', "Change the stock of the selected product (S / Enter)", this::changeStockOfSelected);
        JButton btnNew = Ui.button("New product", 'N', "Add a new product to the catalog (N)", this::newProduct);
        JButton btnBack = Ui.button("Back", 'B', "Back to the admin menu (Esc)", controller::back);

        JPanel buttons = Ui.buttonRow(btnPrice, btnStock, btnNew, btnBack);
        buttons.setBorder(Ui.gap(8, 4, 8, 4));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.CENTER);
        bottom.add(Ui.helpLine("P: change price · S / Enter: change stock · N: new product · Esc: back"),
                BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout());
        root.add(scroll, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        Ui.bindKey(this, "P", this::changePriceOfSelected);
        Ui.bindKey(this, "S", this::changeStockOfSelected);
        Ui.bindKey(this, "N", this::newProduct);
        Ui.bindKey(this, "ESCAPE", controller::back);

        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        updateButtons();
        Ui.focusOnOpen(this, table);

        setSize(Ui.size(820, 440));
        setMinimumSize(Ui.size(640, 300));
        setLocationRelativeTo(owner);
    }

    private Product selectedProduct() {
        return tableModel.getRow(table.getSelectedRow());
    }

    private void updateButtons() {
        boolean selected = selectedProduct() != null;
        btnPrice.setEnabled(selected);
        btnStock.setEnabled(selected);
    }

    private String ask(String title, String message, String value) {
        return (String) JOptionPane.showInputDialog(this, message, title, JOptionPane.PLAIN_MESSAGE,
                null, null, value);
    }

    private void changePriceOfSelected() {
        Product p = selectedProduct();
        if (p == null) return;
        String message = p.getName() + " (cost " + String.format("%.2f €", p.getCostproduction()) + ")";
        String text = String.format("%.2f", p.getCostsale());
        do {
            text = ask("Change price", message, text);
        } while (text != null && !controller.changePrice(p.getId(), text));
    }

    private void changeStockOfSelected() {
        Product p = selectedProduct();
        if (p == null) return;
        String text = String.valueOf(p.getStock());
        do {
            text = ask("Change stock", p.getName(), text);
        } while (text != null && !controller.changeStock(p.getId(), text));
    }

    private void newProduct() {
        boolean saved = FormDialog.show(this, "New product",
                new String[] {"Name", "Description", "Category", "Cost", "Price", "Stock"},
                v -> controller.addProduct(v[0], v[1], v[2], v[3], v[4], v[5]));
        if (saved) {
            int last = tableModel.getRowCount() - 1;
            table.setRowSelectionInterval(last, last);
            table.scrollRectToVisible(table.getCellRect(last, 0, true));
        }
    }

    @Override
    public void showProducts(List<Product> products) {
        Ui.showRows(table, tableModel, products);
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
    public void productsChanged() {
        controller.loadProducts();
    }

    @Override public void cartChanged(int itemCount, double total) { }
    @Override public void ordersChanged() { }
    @Override public void suppliersChanged() { }
}
