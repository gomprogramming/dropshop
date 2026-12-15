// main window of the customer, where you see the catalog and fill the cart (swing version of CatalogWindow)
// a search box that filters by name while you type, a category selector, the table of products
//and the cart summary. enter, double click or "Add to cart" add the selected product, and the cart
//and your orders open with ctrl+k / ctrl+o, the buttons or the menu. esc logs out
// implements CatalogView and ModelListener: when the cart changes only the cart label is updated
//(setText), and when the products change (like the stock after an order) the table model only
//repaints the rows that changed, so the window is never rebuilt
package dropshop.view.gui;

import dropshop.controller.CatalogController;
import dropshop.controller.CatalogView;
import dropshop.model.ModelListener;
import dropshop.model.entities.Product;
import dropshop.view.gui.tables.CatalogTableModel;
import dropshop.view.gui.tables.StockRenderer;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class CatalogFrame extends JFrame implements CatalogView, ModelListener {

    private final CatalogController controller;

    private final JTextField txtSearch = new JTextField(20);
    private final DefaultComboBoxModel<String> categories = new DefaultComboBoxModel<>();
    private final JComboBox<String> cmbCategory = new JComboBox<>(categories);
    private final CatalogTableModel tableModel = new CatalogTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel lblCart = new JLabel();
    private final JButton btnAdd;

    private boolean loadingCategories = false;

    public CatalogFrame(CatalogController controller, GuiApp app) {
        super("DropShop - Catalog");
        this.controller = controller;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.logout();
            }
        });

        // top: greeting, search, category and the cart summary
        txtSearch.setToolTipText("Filters by name while you type (Ctrl+F)");
        JLabel lblCategory = new JLabel("Category:");
        lblCategory.setDisplayedMnemonic('T');
        lblCategory.setLabelFor(cmbCategory);
        cmbCategory.setToolTipText("Show only one category (Alt+T)");

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, Ui.px(8), 0));
        filters.add(new JLabel("Hi, " + controller.getUsername() + "   |   Search:"));
        filters.add(txtSearch);
        filters.add(lblCategory);
        filters.add(cmbCategory);

        lblCart.setFont(lblCart.getFont().deriveFont(Font.BOLD));
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(Ui.gap(8, 4, 8, 12));
        top.add(filters, BorderLayout.CENTER);
        top.add(lblCart, BorderLayout.EAST);

        // center: the products
        Ui.setupTable(table, this::addSelectedToCart);
        table.getColumnModel().getColumn(CatalogTableModel.STOCK_COLUMN).setCellRenderer(new StockRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(Ui.px(220));
        DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
        centered.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(4).setCellRenderer(centered);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(Ui.gap(0, 10, 0, 10));

        // bottom: buttons and shortcuts
        btnAdd = Ui.button("Add to cart", 'A', "Add one unit of the selected product (Enter / double click)",
                this::addSelectedToCart);
        JButton btnCart = Ui.button("Cart", 'C', "Open the cart (Ctrl+K)", () -> app.showCart(this));
        JButton btnOrders = Ui.button("My orders", 'O', "See your orders (Ctrl+O)", () -> app.showMyOrders(this));
        JButton btnLogout = Ui.button("Log out", 'L', "Log out and go back to the login (Esc)", controller::logout);

        JPanel bottom = new JPanel(new BorderLayout());
        JPanel buttons = Ui.buttonRow(btnAdd, btnCart, btnOrders, btnLogout);
        buttons.setBorder(Ui.gap(8, 4, 8, 4));
        bottom.add(buttons, BorderLayout.CENTER);
        bottom.add(Ui.helpLine("Arrows: move · Enter / double click: add to cart · Ctrl+F: search · "
                + "Ctrl+K: cart · Ctrl+O: my orders · F12: text mode · Esc: log out"), BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout());
        root.add(top, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        // menu with the same actions and their accelerators
        JMenu shop = new JMenu("Shop");
        shop.setMnemonic('S');
        shop.add(Ui.menuItem("Search", 'S', "ctrl F", this::focusSearch));
        shop.add(Ui.menuItem("Add to cart", 'A', null, this::addSelectedToCart));
        shop.addSeparator();
        shop.add(Ui.menuItem("Cart", 'C', "ctrl K", () -> app.showCart(this)));
        shop.add(Ui.menuItem("My orders", 'O', "ctrl O", () -> app.showMyOrders(this)));
        shop.addSeparator();
        shop.add(Ui.menuItem("Log out", 'L', "ESCAPE", controller::logout));
        JMenu view = new JMenu("View");
        view.setMnemonic('V');
        view.add(Ui.menuItem("Switch to text mode", 'T', "F12", app::switchToText));
        JMenuBar bar = new JMenuBar();
        bar.add(shop);
        bar.add(view);
        setJMenuBar(bar);

        // live search, and enter or the down arrow in the search box go to the table
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { doSearch(); }
            @Override public void removeUpdate(DocumentEvent e)  { doSearch(); }
            @Override public void changedUpdate(DocumentEvent e) { doSearch(); }
        });
        txtSearch.addActionListener(e -> table.requestFocusInWindow());
        txtSearch.getInputMap().put(KeyStroke.getKeyStroke("DOWN"), "toTable");
        txtSearch.getActionMap().put("toTable", Ui.action(table::requestFocusInWindow));
        cmbCategory.addActionListener(e -> {
            if (!loadingCategories) doSearch();
        });

        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        tableModel.addTableModelListener(e -> updateButtons());
        updateCartLabel(controller.getCartItemCount(), controller.getCartTotal());
        updateButtons();
        Ui.focusOnOpen(this, table);

        setSize(Ui.size(920, 560));
        setMinimumSize(Ui.size(760, 400));
        setLocationRelativeTo(null);
    }

    // used by GuiApp when the window comes back from the text mode: the products and the cart could
    // have changed meanwhile
    void refreshAll() {
        controller.refreshProducts();
        updateCartLabel(controller.getCartItemCount(), controller.getCartTotal());
    }

    private void focusSearch() {
        txtSearch.requestFocusInWindow();
        txtSearch.selectAll();
    }

    private void doSearch() {
        String category = (String) cmbCategory.getSelectedItem();
        controller.search(txtSearch.getText(), category == null ? "All" : category);
    }

    private Product selectedProduct() {
        return tableModel.getRow(table.getSelectedRow());
    }

    private void addSelectedToCart() {
        Product p = selectedProduct();
        if (p != null) controller.addToCart(p.getId());
    }

    private void updateButtons() {
        Product p = selectedProduct();
        btnAdd.setEnabled(p != null && p.getStock() > 0);
    }

    private void updateCartLabel(int itemCount, double total) {
        lblCart.setText(String.format("Cart: %d items · %.2f €", itemCount, total));
    }

    @Override
    public void showCategories(List<String> list) {
        loadingCategories = true;
        categories.removeAllElements();
        for (String c : list) categories.addElement(c);
        loadingCategories = false;
    }

    @Override
    public void showProducts(List<Product> products) {
        Ui.showRows(table, tableModel, products);
    }

    @Override
    public void showError(String message) {
        Ui.error(this, message);
    }

    @Override
    public void goBackToLogin() {
        dispose();
    }

    @Override
    public void cartChanged(int itemCount, double total) {
        updateCartLabel(itemCount, total);
    }

    @Override
    public void productsChanged() {
        controller.refreshProducts();
    }

    @Override public void ordersChanged() { }
    @Override public void suppliersChanged() { }
}
