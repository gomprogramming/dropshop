// base table model of all the swing tables
// it keeps the objects that are shown and a copy of the values of each cell. when new data arrives
// with the same rows (same ids in the same order) it compares the values and only fires an update
// for the rows that changed, so the table repaints just those rows and keeps the selection; if the
// rows are different (new search, rows added or removed) it reloads the whole table
// it's the same idea as the setCell of the text version
// the copy of the values is needed because the model gives back the same objects (they are mutable),
// so comparing the old object with the new one would never notice a change
package dropshop.view.gui.tables;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class RowTableModel<T> extends AbstractTableModel {

    private final String[] columns;
    private final Class<?>[] types;
    private List<T> rows = new ArrayList<>();
    private List<Object[]> values = new ArrayList<>();

    protected RowTableModel(String[] columns, Class<?>[] types) {
        this.columns = columns;
        this.types = types;
    }

    protected abstract int idOf(T item);

    protected abstract Object[] toRow(T item);

    // returns true if the whole table was reloaded, false if only the changed rows were updated
    public boolean setRows(List<T> newRows) {
        List<Object[]> newValues = new ArrayList<>();
        for (T item : newRows) newValues.add(toRow(item));

        boolean sameRows = newRows.size() == rows.size();
        for (int i = 0; sameRows && i < newRows.size(); i++) {
            if (idOf(newRows.get(i)) != idOf(rows.get(i))) sameRows = false;
        }
        rows = new ArrayList<>(newRows);

        if (!sameRows) {
            values = newValues;
            fireTableDataChanged();
            return true;
        }
        for (int i = 0; i < newValues.size(); i++) {
            if (!Arrays.equals(values.get(i), newValues.get(i))) {
                values.set(i, newValues.get(i));
                fireTableRowsUpdated(i, i);
            }
        }
        return false;
    }

    public T getRow(int index) {
        return (index >= 0 && index < rows.size()) ? rows.get(index) : null;
    }

    public int idAt(int index) {
        T item = getRow(index);
        return item == null ? -1 : idOf(item);
    }

    public int indexOfId(int id) {
        for (int i = 0; i < rows.size(); i++) {
            if (idOf(rows.get(i)) == id) return i;
        }
        return -1;
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return types[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        return values.get(row)[column];
    }
}
