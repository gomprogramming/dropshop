// rows of the catalog of the customer: product, category, price, stock and rating
package dropshop.view.gui.tables;

import dropshop.model.entities.Product;

public class CatalogTableModel extends RowTableModel<Product> {

    public static final int STOCK_COLUMN = 3;

    public CatalogTableModel() {
        super(new String[] {"Product", "Category", "Price", "Stock", "Rating"},
              new Class<?>[] {String.class, String.class, Double.class, Integer.class, String.class});
    }

    @Override
    protected int idOf(Product p) {
        return p.getId();
    }

    @Override
    protected Object[] toRow(Product p) {
        String rating = p.getRatingCount() == 0 ? "-" : String.format("%.1f/5", p.getRating());
        return new Object[] {p.getName(), p.getCategory(), p.getCostsale(), p.getStock(), rating};
    }
}
