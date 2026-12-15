// rows of the suppliers screen of the admin: id, name, email, address and shipping days
package dropshop.view.gui.tables;

import dropshop.model.entities.Supplier;

public class SuppliersTableModel extends RowTableModel<Supplier> {

    public SuppliersTableModel() {
        super(new String[] {"ID", "Name", "Email", "Address", "Shipping days"},
              new Class<?>[] {Integer.class, String.class, String.class, String.class, Integer.class});
    }

    @Override
    protected int idOf(Supplier s) {
        return s.getId();
    }

    @Override
    protected Object[] toRow(Supplier s) {
        return new Object[] {s.getId(), s.getName(), s.getEmail(), s.getAddress(), s.getDaysToDeliver()};
    }
}
