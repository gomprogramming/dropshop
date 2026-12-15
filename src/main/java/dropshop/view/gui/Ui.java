//small helpers shared by all the swing windows, so every screen behaves the same way:
// key bindings for the whole window, buttons and menu items with mnemonic, accelerator and tooltip,
//the help line at the bottom, the setup of the tables (whole row, arrows, enter and double click,
//tab leaves the table), the partial refresh of the tables and the JOptionPane messages
// it's package-private because only the windows of this package use it
package dropshop.view.gui;

import com.formdev.flatlaf.util.UIScale;
import dropshop.model.entities.OrderStatus;
import dropshop.view.gui.tables.MoneyRenderer;
import dropshop.view.gui.tables.RowTableModel;
import dropshop.view.gui.tables.StatusRenderer;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

final class Ui {

    private Ui() { }

    // sizes and gaps in pixels are scaled like the fonts on high resolution screens (flatlaf already
    // does it for its own components, these are for the sizes and margins of our windows)
    static int px(int value) {
        return UIScale.scale(value);
    }

    static Dimension size(int width, int height) {
        return new Dimension(px(width), px(height));
    }

    static Insets insets(int top, int left, int bottom, int right) {
        return new Insets(px(top), px(left), px(bottom), px(right));
    }

    static Border gap(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(px(top), px(left), px(bottom), px(right));
    }

    static Action action(Runnable runnable) {
        return new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                runnable.run();
            }
        };
    }

    // runs the action when the key is pressed anywhere inside the window
    static void bindKey(RootPaneContainer window, String key, Runnable action) {
        JRootPane root = window.getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        root.getActionMap().put(key, action(action));
    }

    static JButton button(String text, char mnemonic, String tooltip, Runnable action) {
        JButton button = new JButton(text);
        button.setMnemonic(mnemonic);
        button.setToolTipText(tooltip);
        button.addActionListener(e -> action.run());
        return button;
    }

    // the accelerator can be null when the item has no shortcut
    static JMenuItem menuItem(String text, char mnemonic, String accelerator, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.setMnemonic(mnemonic);
        if (accelerator != null) item.setAccelerator(KeyStroke.getKeyStroke(accelerator));
        item.addActionListener(e -> action.run());
        return item;
    }

    static JPanel buttonRow(JComponent... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, px(6), 0));
        for (JComponent c : components) row.add(c);
        return row;
    }

    // the line with the main shortcuts at the bottom of every window, like in the text version
    static JLabel helpLine(String text) {
        JLabel label = new JLabel(text);
        Color line = UIManager.getColor("Separator.foreground");
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, line != null ? line : Color.LIGHT_GRAY),
                gap(5, 10, 5, 10)));
        Color text2 = UIManager.getColor("Label.disabledForeground");
        if (text2 != null) label.setForeground(text2);
        return label;
    }

    // gives the focus to the component when the window opens
    static void focusOnOpen(Window window, JComponent component) {
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                component.requestFocusInWindow();
            }
        });
    }

    // whole row selection, one row at a time, arrows to move, tab goes to the next control instead
    // of the next cell, and enter or double click run the main action (if there's no main action,
    // enter is left for the default button of the window)
    static void setupTable(JTable table, Runnable mainAction) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Double.class, new MoneyRenderer());
        table.setDefaultRenderer(OrderStatus.class, new StatusRenderer());
        table.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        table.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);

        InputMap keys = table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        if (mainAction == null) {
            keys.put(KeyStroke.getKeyStroke("ENTER"), "none");
            return;
        }
        keys.put(KeyStroke.getKeyStroke("ENTER"), "mainAction");
        table.getActionMap().put("mainAction", action(mainAction));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)
                        && table.rowAtPoint(e.getPoint()) >= 0) {
                    mainAction.run();
                }
            }
        });
    }

    // gives new rows to a table. if they are the same rows the table model only repaints the ones
    // that changed and the selection stays as it is; if not, the table is reloaded and the same item
    // is selected again (or the one in the same position) so the user doesn't lose their place
    static <T> void showRows(JTable table, RowTableModel<T> model, List<T> rows) {
        int selectedRow = table.getSelectedRow();
        int selectedId = model.idAt(selectedRow);
        if (!model.setRows(rows) || model.getRowCount() == 0) return;

        int index = model.indexOfId(selectedId);
        if (index < 0) index = Math.min(Math.max(selectedRow, 0), model.getRowCount() - 1);
        table.setRowSelectionInterval(index, index);
        table.scrollRectToVisible(table.getCellRect(index, 0, true));
    }

    // messages go on top of the window that has the focus (for example a form that is still open)
    private static Component parentOf(Component fallback) {
        Window active = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        return active != null ? active : fallback;
    }

    static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parentOf(parent), message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parentOf(parent), message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirm(Component parent, String title, String message) {
        return JOptionPane.showConfirmDialog(parentOf(parent), message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // used for the order details: monospaced so the columns line up like in the text version
    static void showText(Component parent, String title, String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, area.getFont().getSize()));
        JOptionPane.showMessageDialog(parentOf(parent), area, title, JOptionPane.PLAIN_MESSAGE);
    }
}
