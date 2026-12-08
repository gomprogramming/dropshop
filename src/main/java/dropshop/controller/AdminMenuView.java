// interface with what AdminMenuController needs from the admin menu screen
// (it's basically just going back to the login after logging out)
// the controller only sees this interface and AdminMenuWindow implements it with lanterna,
// so in project 2 a swing window could implement the same interface and the controller
// and the model stay exactly the same
package dropshop.controller;

public interface AdminMenuView {
    void goBackToLogin();
}