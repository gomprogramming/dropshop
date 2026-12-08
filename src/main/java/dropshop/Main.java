// this is where everything starts
// it opens the database (dropshop.db), creates the model and starts the lanterna screen with the
// "conqueror" colour theme, and then TextApp takes over and shows the login
// the database is opened with try-with-resources so it always gets closed at the end, and if it
// can't be opened we just show a short message instead of a huge java error
package dropshop;

import com.googlecode.lanterna.bundle.LanternaThemes;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import dropshop.model.ShopModel;
import dropshop.model.dao.DataAccessException;
import dropshop.model.dao.Database;
import dropshop.view.TextApp;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Database db = new Database("dropshop.db")) {
            ShopModel model = new ShopModel(db);
            Screen screen = new DefaultTerminalFactory().createScreen();
            screen.startScreen();
            MultiWindowTextGUI gui = new MultiWindowTextGUI(screen);
            gui.setTheme(LanternaThemes.getRegisteredTheme("conqueror"));

            try {
                new TextApp(model, gui).start();
            } finally {
                screen.stopScreen();
            }
        } catch (DataAccessException e) {
            System.err.println("Database error: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("Cause: " + e.getCause().getMessage());
            }
            System.err.println("Check that dropshop.db is not in use or damaged (delete it to start again).");
            System.exit(1);
        }
    }
}
