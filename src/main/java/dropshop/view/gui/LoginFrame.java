//the first window, the login for customers and for the admin (swing version of LoginWindow)
// the DropShop logo, the user and password fields, the log in and exit buttons and the shortcuts
// at the bottom. "Log in" is the default button, so enter logs in from any field
//it implements LoginView: the controller decides what happens and calls showError(),
// openCustomerArea() or openAdminArea(), and GuiApp hides this window and opens the right one
//if the login fails the password is cleared so you can type it again directly
package dropshop.view.gui;

import dropshop.controller.LoginController;
import dropshop.controller.LoginView;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame implements LoginView {

    private final GuiApp app;
    private final JTextField txtUser = new JTextField(18);
    private final JPasswordField txtPass = new JPasswordField(18);

    public LoginFrame(LoginController controller, GuiApp app) {
        super("DropShop - Log in");
        this.app = app;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel logo = new JLabel("DROPSHOP", SwingConstants.CENTER);
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, logo.getFont().getSize2D() * 2));
        JLabel slogan = new JLabel("your store, no stock", SwingConstants.CENTER);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setDisplayedMnemonic('U');
        lblUser.setLabelFor(txtUser);
        JLabel lblPass = new JLabel("Password:");
        lblPass.setDisplayedMnemonic('P');
        lblPass.setLabelFor(txtPass);

        JButton btnLogin = Ui.button("Log in", 'L', "Log in (Enter)",
                () -> controller.login(txtUser.getText(), new String(txtPass.getPassword())));
        JButton btnExit = Ui.button("Exit", 'E', "Close DropShop (Esc)", this::dispose);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBorder(Ui.gap(20, 30, 20, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = Ui.insets(4, 4, 4, 4);
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        center.add(logo, c);
        c.gridy = 1;
        c.insets = Ui.insets(0, 4, 18, 4);
        center.add(slogan, c);

        c.insets = Ui.insets(4, 4, 4, 4);
        c.gridwidth = 1;
        c.gridy = 2;
        c.anchor = GridBagConstraints.LINE_END;
        c.fill = GridBagConstraints.NONE;
        center.add(lblUser, c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        center.add(txtUser, c);
        c.gridx = 0;
        c.gridy = 3;
        c.anchor = GridBagConstraints.LINE_END;
        c.fill = GridBagConstraints.NONE;
        center.add(lblPass, c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        center.add(txtPass, c);

        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;
        c.insets = Ui.insets(16, 4, 4, 4);
        center.add(Ui.buttonRow(btnLogin, btnExit), c);

        JPanel root = new JPanel(new BorderLayout());
        root.add(center, BorderLayout.CENTER);
        root.add(Ui.helpLine("Tab: next field · Enter: log in · F12: text mode · Esc: exit"),
                BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(btnLogin);
        Ui.bindKey(this, "ESCAPE", this::dispose);
        Ui.bindKey(this, "F12", app::switchToText);
        Ui.focusOnOpen(this, txtUser);

        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    // called by GuiApp when the user comes back after logging out
    void reset() {
        txtPass.setText("");
        txtUser.requestFocusInWindow();
    }

    @Override
    public void showError(String message) {
        Ui.error(this, message);
        txtPass.setText("");
        txtPass.requestFocusInWindow();
    }

    @Override
    public void openCustomerArea(String username) {
        app.showCatalog();
    }

    @Override
    public void openAdminArea(String username) {
        app.showAdminMenu();
    }
}
