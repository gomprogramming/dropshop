// rows of the products and stock screen of the admin: id, name, category, cost, price, stock and sold
package dropshop.view.gui.tables;

import dropshop.model.entities.Product;

public class ProductsTableModel extends RowTableModel<Product> {

    public static final int STOCK_COLUMN = 5;

    public ProductsTableModel() {
        super(new String[] {"ID", "Name", "Category", "Cost", "Price", "Stock", "Sold"},
              new Class<?>[] {Integer.class, String.class, String.class, Double.class, Double.class,
                              Integer.class, Integer.class});
    }

    @Override
    protected int idOf(Product p) {
        return p.getId();
    }

    @Override
    protected Object[] toRow(Product p) {
        return new Object[] {p.getId(), p.getName(), p.getCategory(), p.getCostproduction(),
                p.getCostsale(), p.getStock(), p.getNumsales()};
    }
}
