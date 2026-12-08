// controller of the admin menu
// it doesn't do much, it gives the window the admin's name and handles the log out
// opening the other admin screens is just navigation so that's done in TextApp
// like all the controllers it doesn't use lanterna, it only talks to the AdminMenuView interface,
// that's the MVC separation the teacher asked for, the view can change without touching this
package dropshop.controller;

import dropshop.model.ShopModel;

public class AdminMenuController {
    private final ShopModel model;
    private AdminMenuView view;

    public AdminMenuController(ShopModel model) {
        this.model = model;
    }

    public void setView(AdminMenuView view) {
        this.view = view;
    }

    public String getUsername() {
        return model.getCurrentUser().getUsername();
    }

    public void logout() {
        model.logout();
        view.goBackToLogin();
    }
}