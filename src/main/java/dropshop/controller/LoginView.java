// interface with what LoginController needs from the login screen: show an error, open the
// customer part or open the admin part
// LoginWindow implements it with lanterna, but another view (for example the swing one of
// project 2) could implement it too without touching the controller
package dropshop.controller;

public interface LoginView {
    void showError(String message);
    void openCustomerArea(String username);
    void openAdminArea(String username);
}