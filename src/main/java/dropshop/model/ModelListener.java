// this is the observer pattern between the model and the windows
// when something changes (the cart, the orders, the products or the suppliers) the model calls
// these methods, and each window only reacts to what affects it and refreshes just that part
// this is one of the things the teacher insisted on: the interface shouldn't redraw the whole
// screen every time you do something, only the part that changed
// it also keeps windows that are open on top of each other in sync (like the catalog under the
// cart), and in project 2 several views could be listening to the same model
package dropshop.model;

public interface ModelListener {
    void cartChanged(int itemCount, double total);
    void ordersChanged();
    void productsChanged();
    void suppliersChanged();
}
