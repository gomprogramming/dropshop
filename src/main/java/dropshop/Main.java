// this is where everything starts
// it opens the database (dropshop.db), creates the model and starts the graphic interface (swing,
// GuiApp). with the argument --text it starts the text one as in project 1: the lanterna screen
// with the "conqueror" colour theme, and then TextApp takes over and shows the login
// project 2: the two modes can take turns at runtime with the same model, so the session and the
// cart are kept (View > Switch to text mode or F12 in the windows, and F12 in the text mode).
// lanterna always runs on this thread and swing on its own one (the EDT), and while one mode is
// in use the other one is stopped, so they never touch the model at the same time
// the database is opened with try-with-resources so it always gets closed at the end (in the
// graphic mode this thread waits until the windows are closed), and if it can't be opened we just
// show a short message instead of a huge java error
package dropshop;

import com.googlecode.lanterna.bundle.LanternaThemes;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import dropshop.model.ShopModel;
import dropshop.model.dao.DataAccessException;
import dropshop.model.dao.Database;
import dropshop.view.TextApp;
import dropshop.view.gui.GuiApp;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Database db = new Database("dropshop.db")) {
            ShopModel model = new ShopModel(db);
            GuiApp guiApp = new GuiApp(model);
            // without a display (for example over ssh) only the text mode can be used
            boolean textMode = List.of(args).contains("--text") || GraphicsEnvironment.isHeadless();

            while (true) {
                if (textMode) {
                    if (!runTextMode(model)) break;
                    textMode = GraphicsEnvironment.isHeadless();
                } else {
                    if (!guiApp.run()) break;
                    textMode = true;
                }
            }
            guiApp.close();
        } catch (DataAccessException e) {
            System.err.println("Database error: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("Cause: " + e.getCause().getMessage());
            }
            System.err.println("Check that dropshop.db is not in use or damaged (delete it to start again).");
            System.exit(1);
        }
    }

    // the text mode, on the screen that matches the session. returns true if the user pressed F12
    private static boolean runTextMode(ShopModel model) throws IOException {
        TerminalScreen screen = new DefaultTerminalFactory().createScreen();
        screen.startScreen();
        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen);
        gui.setTheme(LanternaThemes.getRegisteredTheme("conqueror"));

        try {
            return new TextApp(model, gui).startAtSession();
        } finally {
            screen.stopScreen();
            screen.getTerminal().close();   // leaves the terminal as it was, so it can be opened again
        }
    }
}
