// small form in a modal dialog, used for "new product" and "new supplier"
//one label and one text field per value laid out with GridBagLayout, Save is the default button
//(enter) and esc closes it without saving
// if saving fails the controller shows the error and the dialog stays open with what was typed,
//so the user only has to fix the wrong field
package dropshop.view.gui;

import javax.swing.*;
import java.awt.*;
import java.util.function.Predicate;

class FormDialog extends JDialog {

    private final JTextField[] fields;
    private boolean saved = false;

    // onSave gets the typed values in the same order as the labels and returns true if they were saved
    static boolean show(Window owner, String title, String[] labels, Predicate<String[]> onSave) {
        FormDialog dialog = new FormDialog(owner, title, labels, onSave);
        dialog.setVisible(true);
        return dialog.saved;
    }

    private FormDialog(Window owner, String title, String[] labels, Predicate<String[]> onSave) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(Ui.gap(12, 12, 6, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = Ui.insets(4, 4, 4, 4);
        fields = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i] + ":");
            fields[i] = new JTextField(24);
            label.setLabelFor(fields[i]);

            c.gridx = 0;
            c.gridy = i;
            c.weightx = 0;
            c.anchor = GridBagConstraints.LINE_END;
            c.fill = GridBagConstraints.NONE;
            form.add(label, c);
            c.gridx = 1;
            c.weightx = 1;
            c.anchor = GridBagConstraints.LINE_START;
            c.fill = GridBagConstraints.HORIZONTAL;
            form.add(fields[i], c);
        }

        JButton btnSave = Ui.button("Save", 'S', "Save (Enter)", () -> {
            if (onSave.test(values())) {
                saved = true;
                dispose();
            }
        });
        JButton btnCancel = Ui.button("Cancel", 'C', "Close without saving (Esc)", this::dispose);
        JPanel buttons = Ui.buttonRow(btnSave, btnCancel);
        buttons.setBorder(Ui.gap(6, 12, 12, 12));

        JPanel root = new JPanel(new BorderLayout());
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(btnSave);
        Ui.bindKey(this, "ESCAPE", this::dispose);

        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
    }

    private String[] values() {
        String[] values = new String[fields.length];
        for (int i = 0; i < fields.length; i++) values[i] = fields[i].getText();
        return values;
    }
}
