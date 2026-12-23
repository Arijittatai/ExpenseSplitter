# Expense Splitter (Java CLI)

A console-based expense splitting application built with pure Java, supporting group-wise tracking, multiple payers per expense, flexible split modes, greedy debt simplification, and CSV persistence.

## Features
- **User & Group Management:** Create users and organize expenses into separate groups (e.g., trips, mess, feasts).
- **Multiple Payers:** Support single or split payments (e.g., `u1:400,u2:400,u3:200`).
- **Split Types:** `EQUAL`, `EXACT`, and `PERCENTAGE` splits with rounding/validation checks.
- **Simplified Settlements:** Uses a `PriorityQueue`-based greedy algorithm to minimize transactions within a group.
- **CSV Persistence:** Automatically saves and loads users, groups, and expenses in the `data/` directory.

## Project Structure
```text
ExpenseSplitter/
├── src/
│   ├── model/
│   │   ├── Expense.java
│   │   ├── Group.java
│   │   ├── SplitType.java
│   │   └── User.java
│   ├── service/
│   │   ├── ExpenseManager.java
│   │   └── FileStorage.java
│   └── Main.java
├── data/               # Auto-generated CSV files (users, groups, expenses)
└── README.md
```

## Prerequisites
- Java JDK (tested with modern JDK builds; see [Oracle Java Downloads](https://www.oracle.com/in/java/technologies/downloads/))

## How to Compile & Run
```bash
javac -d out src/model/*.java src/service/*.java src/Main.java
java -cp out Main
```

## Sample Usage
1. Add users (`u1`, `u2`, `u3`, `u4`).
2. Create a group (`g1`, e.g., `Feast`) with member IDs.
3. Add an expense with multiple payers (`u1:400,u2:400,u3:200`), participants (`u1,u2,u3,u4`), and split type (`EQUAL`).
4. View group balances and simplified settlements.
5. Exit—data is persisted in `data/` and reloaded on next launch.

## Sample Output
<img width="263" height="317" alt="image" src="https://github.com/user-attachments/assets/d1ff3305-94f9-4155-87cf-fe641552de3e" />

```text
--- Balances for kaikhali ---
Supriyo gets back: Rs. 135.50
Bikram owes: Rs. 30.50
Rahul owes: Rs. 40.50
Babu owes: Rs. 64.50

--- Simplified Settlements for kaikhali ---
Babu pays Supriyo: Rs. 64.50
Rahul pays Supriyo: Rs. 40.50
Bikram pays Supriyo: Rs. 30.50
