// rows of the cart: product, quantity, unit price and subtotal (one CartLine per row)
package dropshop.view.gui.tables;

import dropshop.controller.CartLine;

public class CartTableModel extends RowTableModel<CartLine> {

    public CartTableModel() {
        super(new String[] {"Product", "Qty", "Unit price", "Subtotal"},
              new Class<?>[] {String.class, Integer.class, Double.class, Double.class});
    }

    @Override
    protected int idOf(CartLine line) {
        return line.productId();
    }

    @Override
    protected Object[] toRow(CartLine line) {
        return new Object[] {line.productName(), line.quantity(), line.unitPrice(), line.subtotal()};
    }
}
