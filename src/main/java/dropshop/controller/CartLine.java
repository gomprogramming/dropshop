// one row of the cart already prepared to be shown on screen
// it's a java record (a small class just for data) with the product id, name, quantity,
// unit price and the subtotal
// CartController builds these so the view doesn't have to ask the model for each product
package dropshop.controller;

public record CartLine(int productId, String productName, int quantity, double unitPrice) {
    public double subtotal() {
        return unitPrice * quantity;
    }
}