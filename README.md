# CampusBikeShare 🚲

Our pair project for CNIT 25501 (Java with OOP). Made by Bode Sheridan and Lucas Lee.

It's a desktop app for keeping track of the bikes in a campus bike share. You can add bikes, edit them, delete them, and see them all in a table. Each bike has a tag (like BK-101), a model, an hourly rate, and whether it's available or in use. Everything gets saved in an Oracle database, so your bikes are still there next time you open it.

## What it does

- Create, update, delete and clear, all from one window
- Click a bike in the table and it fills the form so you can edit it
- Asks "are you sure?" before deleting anything
- Won't let you save junk: blank tag, blank model, no rate, a word as the rate, or a negative rate all get an error message instead
- Starts you off with 10 sample bikes the first time you run it
- If the database is down it tells you instead of just crashing
- You can switch between Oracle and in-memory storage by changing one line in `Main`

## How the code is set up

We used MVC (model, view, controller):

src/campusbikeshare/
├── Main.java                            starts everything
├── model/
│   ├── Item.java                        a bike
│   ├── ItemRepository.java              the interface both storage classes use
│   ├── InMemoryItemRepository.java      keeps bikes in a list
│   └── PersistentItemRepository.java    keeps bikes in Oracle
├── view/
│   ├── ItemView.java                    the window
│   └── ItemTableModel.java              what shows up in the table
└── controller/
    └── ItemController.java              handles the button clicks

Basically the view just shows stuff, the controller decides what happens when you click something, and the model holds the data. The controller only talks to the `ItemRepository` interface, so it doesn't care whether the bikes are in a list or in Oracle.

## What you need

- Java 17+
- NetBeans
- A Purdue Oracle account (we use Purdue's `oracle.tech.purdue.edu` server)
- Campus Wi-Fi or the Purdue VPN, since the database server is only reachable from Purdue's network
- `ojdbc11.jar` in the `lib` folder (the Oracle driver)

## Setting it up

1. Clone it and open the folder in NetBeans (File → Open Project).
2. Copy `db.properties.example`, rename the copy to `db.properties`, and put in your own Oracle username and password:
   url=jdbc:oracle:thin:@oracle.tech.purdue.edu:1521:TECH
   user=your_username
   password=your_password
   Don't commit `db.properties`, it has your password in it (it's already in `.gitignore`).
3. Be on campus Wi-Fi or connected to the Purdue VPN.

## Running it

In NetBeans just hit **F6**.

To run the jar: do Clean and Build (Shift+F11), copy the whole `dist` folder somewhere, put `db.properties` in it next to the jar, open a terminal in that folder and run:

java -jar CampusBikeShare_M4.jar

Make sure the `lib` folder stays next to the jar or it can't find the Oracle driver.

First time you run it, it makes the `BikeShare` table and adds the 10 sample bikes.

No Oracle? In `Main.java` comment out the `PersistentItemRepository` line and uncomment the `InMemoryItemRepository` one. It'll work, but nothing saves after you close it.

## The database

Just one table, `BikeShare`:

| Column | Type | What it is |
| --- | --- | --- |
| `ID` | `NUMBER` | picked by the app (next number up) |
| `Tag` | `VARCHAR2(20)` | like BK-101 |
| `Model` | `VARCHAR2(100)` | the bike model |
| `HourlyRate` | `NUMBER(5,2)` | price per hour |
| `Available` | `NUMBER(1)` | 1 = available, 0 = in use |

## Known issues

- Rates can't go over 999.99 because of how the column is set up
- If you delete every bike and restart, the 10 sample bikes come back
- Run the jar from its own folder or it won't find `db.properties`

## Who did what

- **Bode:** the window and controller side (`Item`, `ItemRepository`, `ItemView`, `ItemTableModel`, `ItemController`)
- **Lucas:** the storage and startup side (`InMemoryItemRepository`, `PersistentItemRepository`, `Main`)
