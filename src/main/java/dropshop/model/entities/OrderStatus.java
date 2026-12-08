// the states an order can have: PENDING, SENT_TO_SUPPLIER, SHIPPED, DELIVERED and CANCELLED
// we used an enum so an order can't end up with a status that doesn't exist
package dropshop.model.entities;


public enum OrderStatus {
    PENDING,
    SENT_TO_SUPPLIER,
    SHIPPED,
    DELIVERED,
    CANCELLED
}
