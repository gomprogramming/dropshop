# DropShop

DropShop is a dropshipping store built for the Human-Computer Interaction course. Customers
browse a catalog, fill a cart and place orders; the administrator manages orders, products, stock
and suppliers and sees sales statistics. All data is stored in a local SQLite database
(`dropshop.db`).

- **Project 1**: text-mode interface (TUI) with Lanterna.
- **Project 2**: the same application with a graphical interface (Swing + FlatLaf). Only the view
  layer was added: the model and the controllers are exactly the same as in Project 1.

## Requirements

- Java 21
- Maven 3.9+
- For the text mode: a UTF-8 terminal; about 110 x 28 characters is recommended so every shortcut line fits

## How to run

From the project root:

```bash
mvn compile exec:java                        # graphical mode (default)
mvn compile exec:java -Dexec.args="--text"   # text mode, as in Project 1
```

The first run creates `dropshop.db` and fills it with sample data. Without a display (for example
over SSH) the application starts in text mode.

## Switching mode at runtime

Both modes use the same model, so the session and the cart are kept when switching:

- **Graphical → text**: menu **View → Switch to text mode** or `F12` (in the login, the catalog or the
  admin menu). The windows are hidden and the text mode opens **in the terminal where the
  application was started**, on the equivalent screen (login, catalog or admin menu).
- **Text → graphical**: `F12` in any text window. The windows come back with the current data.
  This also works when the application was started with `--text`.

## Test users

| Role     | Username   | Password      |
|----------|------------|---------------|
| Admin    | `admin`    | `admin123`    |
| Customer | `customer` | `customer123` |

## Shortcuts of the graphical mode

Every window shows its main shortcuts in the bottom line, every button has a mnemonic
(`Alt` + underlined letter) and a tooltip with its shortcut, and in the tables `Enter` or a double
click run the main action.

| Window          | Keys                                                                                     |
|-----------------|------------------------------------------------------------------------------------------|
| Login           | `Tab` next field · `Enter` log in · `F12` text mode · `Esc` exit                          |
| Catalog         | `Enter` / double click add to cart · `Ctrl+F` search · `Ctrl+K` cart · `Ctrl+O` my orders · `F12` text mode · `Esc` log out |
| Cart            | `+` / `-` quantity · `Delete` remove · `Enter` place order · `Esc` back                   |
| My orders       | `Enter` / double click details · `X` / `Delete` cancel order · `Esc` back                 |
| Admin menu      | Arrows / `Tab` move · `Enter` open · `Ctrl+1..4` open directly · `F12` text mode · `Esc` log out |
| Manage orders   | `Enter` / double click details · `A` advance to next stage · `Esc` back                   |
| Products        | `P` change price · `S` / `Enter` change stock · `N` new product · `Esc` back              |
| Suppliers       | `N` new supplier · `Esc` back                                                             |
| Statistics      | `Esc` back                                                                                |
| Forms           | `Enter` save · `Esc` cancel                                                               |

## Shortcuts of the text mode

| Window          | Keys                                                                          |
|-----------------|-------------------------------------------------------------------------------|
| Login           | `Tab` next field · `Enter` press · `Esc` exit                                 |
| Catalog         | `Enter` add to cart · `C` cart · `O` my orders · `Tab` switch area · `Esc` log out |
| Cart            | `+` / `-` quantity · `Del` remove · `Tab` buttons · `Esc` back                |
| My orders       | `Enter` details · `X` cancel order · `Esc` back                               |
| Admin menu      | Arrows move · `Enter` open · `Esc` log out                                    |
| Manage orders   | `Enter` details · `A` advance to next stage · `Esc` back                      |
| Products        | `P` change price · `S` change stock · `N` new product · `Esc` back            |
| Suppliers       | `N` new supplier · `Esc` back                                                 |
| Statistics      | `Esc` back                                                                    |
| Any window      | `F12` graphical mode                                                          |

## MVC structure

- `dropshop.model` – `ShopModel`: business rules, in-memory lists, notifies `ModelListener`s and saves every change through the DAOs.
- `dropshop.model.entities` – `User`, `Product`, `Supplier`, `Order`, `OrderLine`, `OrderStatus`, `Cart`.
- `dropshop.model.dao` – SQLite access: `Database` plus one DAO per table (only `PreparedStatement`).
- `dropshop.controller` – one controller and one view interface per screen (no Lanterna or Swing code).
- `dropshop.view` – Lanterna windows implementing the view interfaces; `TextApp` navigates between them.
- `dropshop.view.gui` – Swing windows implementing the same view interfaces; `GuiApp` navigates between them.
- `dropshop.view.gui.tables` – table models and cell renderers of the Swing tables.
- `dropshop.Main` – opens the database, creates the only model and starts the graphical or the text mode.

## How the graphical view was added without touching the logic

Each controller only knows its screen through an interface (`CatalogView`, `CartView`, ...), and
the windows learn about changes through `ModelListener`. So the graphical mode is just a new set
of windows (`CatalogFrame`, `CartDialog`, ...) that implement the same interfaces and use the same
controllers, and `GuiApp` connects them exactly like `TextApp` does with the Lanterna windows.
Nothing in `dropshop.model` or `dropshop.controller` was changed.

- **Partial refresh**: every table has its own `AbstractTableModel` (`RowTableModel`). When new data
  arrives with the same rows it only fires `fireTableRowsUpdated` for the rows that changed (so the
  selection is kept), and only reloads the table when the rows are different. Labels are updated
  with `setText`; windows are never rebuilt to show new data.
- **Threads**: Swing runs on the event dispatch thread and Lanterna on the main thread. Only one
  mode is active at a time: before the text mode starts, the Swing windows are hidden and stop
  listening to the model, and when the graphical mode comes back they listen again and reload
  their data. This way the model is never used by both threads at the same time.
- The only changes outside the new package are `Main` (mode selection and switching), `pom.xml`
  (FlatLaf) and one new method in `TextApp` (`startAtSession`: start on the screen of the session
  and handle `F12`). The text windows were not modified.

## Resetting the data

Close the application and delete the database; it is recreated with the sample data on the next run:

```bash
rm dropshop.db
```
