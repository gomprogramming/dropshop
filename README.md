# DropShop

DropShop is a text-mode (TUI) dropshipping store, built for the Human-Computer Interaction
course (Project 1). Customers browse a catalog, fill a cart and place orders; the administrator
manages orders, products, stock and suppliers and sees sales statistics with an ASCII chart.
All data is stored in a local SQLite database (`dropshop.db`).

## Requirements

- Java 21
- Maven 3.9+
- A UTF-8 terminal; about 110 x 28 characters is recommended so every shortcut line fits

## How to run

From the project root:

```bash
mvn compile exec:java
```

The first run creates `dropshop.db` and fills it with sample data.

## Test users

| Role     | Username   | Password      |
|----------|------------|---------------|
| Admin    | `admin`    | `admin123`    |
| Customer | `customer` | `customer123` |

## Main shortcuts

Every window shows its own shortcuts in the bottom line.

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

## MVC structure

- `dropshop.model` – `ShopModel`: business rules, in-memory lists, notifies `ModelListener`s and saves every change through the DAOs.
- `dropshop.model.entities` – `User`, `Product`, `Supplier`, `Order`, `OrderLine`, `OrderStatus`, `Cart`.
- `dropshop.model.dao` – SQLite access: `Database` plus one DAO per table (only `PreparedStatement`).
- `dropshop.controller` – one controller and one view interface per screen (no Lanterna code).
- `dropshop.view` – Lanterna windows implementing the view interfaces; `TextApp` navigates between them.
- `dropshop.Main` – opens the database, creates the model and starts the text GUI.

## Resetting the data

Close the application and delete the database; it is recreated with the sample data on the next run:

```bash
rm dropshop.db
```
