// controller of the login
// it checks that both fields are filled in, asks the model to log in and depending on the role
// opens the customer catalog or the admin menu
// if the user or the password is wrong it just tells the view to show the error
// it only talks to the LoginView interface, no lanterna, so the login logic is separated from
// the interface like the teacher wanted
package dropshop.controller;

import dropshop.model.ShopModel;
import dropshop.model.entities.User;

public class LoginController {
    private final ShopModel model;
    private LoginView view;

    public LoginController(ShopModel model) {
        this.model = model;
    }

    public void setView(LoginView view) {
        this.view = view;
    }

    public void login(String username, String password) {
        if (username.isBlank() || password.isBlank()) {
            view.showError("Enter your username and password");
            return;
        }
        try {
            User user = model.login(username, password);
            if (user.isAdmin()) {
                view.openAdminArea(user.getUsername());
            } else {
                view.openCustomerArea(user.getUsername());
            }
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }
}