# 📚 Library Management System

<div align="center">

[![Java Version](https://img.shields.io/badge/Java-11%2B-blue?style=for-the-badge&logo=java&logoColor=white)](https://www.oracle.com/java/)
[![Database](https://img.shields.io/badge/MySQL-8.0%2B-orange?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Driver](https://img.shields.io/badge/Connector%2FJ-JDBC-red?style=for-the-badge&logo=connection-share&logoColor=white)](https://dev.mysql.com/downloads/connector/j/)
[![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)](https://opensource.org/licenses/MIT)

A high-performance, robust, and reliable console-based **Library Management System** built with **Core Java**, **JDBC (Java Database Connectivity)**, and **MySQL**. It features complete CRUD operations, membership registration, real-time book availability tracking, and automated late fine calculations.

[🚀 Key Features](#-key-features) • [🏗️ Architecture](#-architecture) • [🗄️ Database Schema](#-database-schema) • [💻 Interface Mockup](#-interface-mockup) • [⚙️ Setup & Installation](#-setup--installation) • [📈 System Flowcharts](#-system-flowcharts)

</div>

---

## 🌟 Key Features

| Feature | Description | Implementation Detail |
| :--- | :--- | :--- |
| **📖 Book Management** | Easily register new books into the catalog, track total copies vs. available copies. | Prepared SQL insertions & transactional updates. |
| **👥 Member Directory** | Register system users with validated contact details (Name, Email, Phone). | Unique indexes on database constraints. |
| **🔑 Smart Borrowing** | Issue books to members with active verification of real-time stock availability. | Transaction-safe inventory checks. |
| **💰 Automated Fines** | Calculate fine amounts dynamically upon return. Standard limit: **14 days**, fine: **$2.00 per extra day**. | MySQL SQL `DATEDIFF` query & updates. |
| **🔒 Safe Execution** | Prevents SQL injection attacks by employing parameterized queries. | Java `PreparedStatement` integration. |

---

## 🏗️ Architecture

The application adopts a modular layered design pattern separating the core presentation layer, the data entities, and the persistence manager:

```mermaid
graph TD
    User([👤 Administrator / Librarian]) -->|Interacts via CLI| LS[💻 LibrarySystem.java - Main Menu]
    LS -->|Creates & Manipulates| Book[📦 Book.java Entity]
    LS -->|Creates & Manipulates| Member[📦 Member.java Entity]
    LS -->|Requests Operations| DM[⚙️ DatabaseManager.java - JDBC Engine]
    DM -->|Establishes Connection| Conn[🔌 java.sql.Connection]
    DM -->|Executes Prepared SQL| SQL[(🗄️ MySQL Database: library_db)]
```

---

## 🗄️ Database Schema

The database `library_db` is designed with strict relational constraints and foreign key mappings to ensure referential integrity:

```mermaid
erDiagram
    BOOKS {
        int id PK "AUTO_INCREMENT"
        varchar title "NOT NULL"
        varchar author "NOT NULL"
        varchar isbn UK "NOT NULL"
        int total_copies "NOT NULL"
        int available_copies "NOT NULL"
    }

    MEMBERS {
        int id PK "AUTO_INCREMENT"
        varchar name "NOT NULL"
        varchar email UK "NOT NULL"
        varchar phone "NOT NULL"
    }

    TRANSACTIONS {
        int id PK "AUTO_INCREMENT"
        int book_id FK "NOT NULL"
        int member_id FK "NOT NULL"
        date issue_date "NOT NULL"
        date return_date "NULLABLE"
        decimal fine "DEFAULT 0.0"
    }

    MEMBERS ||--o{ TRANSACTIONS : "places"
    BOOKS ||--o{ TRANSACTIONS : "references"
```

---

## 📈 System Flowcharts

### 1. Book Issuing Workflow
Ensures that a book is checked out only when stock is available and registers the transaction details.

```mermaid
flowchart TD
    A([Start Issue Request]) --> B[Input Book ID & Member ID]
    B --> C{Check Book Availability<br/>available_copies > 0?}
    C -- No --> D[❌ Display "Book Unavailable/Doesn't Exist"]
    C -- Yes --> E[📝 Insert Transaction into 'transactions' table]
    E --> F[📉 Decrement available_copies by 1 in 'books' table]
    F --> G[✅ Display "Book Issued Successfully!"]
    D --> H([End Request])
    G --> H
```

### 2. Book Returning & Fine Calculation Workflow
Calculates late returns using direct database calendar comparisons and updates inventories safely.

```mermaid
flowchart TD
    A([Start Return Request]) --> B[Input Transaction ID]
    B --> C{Active Transaction Found<br/>return_date IS NULL?}
    C -- No --> D[❌ Display "Transaction ID Not Found / Already Returned"]
    C -- Yes --> E[📅 Calculate Days Borrowed using DATEDIFF]
    E --> F{Days Borrowed > 14?}
    F -- Yes --> G[💰 Calculate Fine: days_borrowed - 14 * $2.00]
    F -- No --> H[💲 Fine = $0.00]
    G --> I[📝 Update transaction: return_date = CURRENT_DATE, fine = fine]
    H --> I
    I --> J[📈 Increment available_copies by 1 in 'books' table]
    J --> K[✅ Display Return & Fine Info]
    D --> L([End Request])
    K --> L
```

---

## 💻 Interface Mockup

Here is a preview of the console application's runtime command-line interface:

```ansi
===============================================
      Core Java Library Management System      
===============================================
1. Add a Book
2. View All Books
3. Register a Member
4. View All Members
5. Issue a Book
6. Return a Book (Calculates Fine)
0. Exit
Enter your choice: 5

Enter Book ID to issue: 104
Enter Member ID: 22
Book Issued Successfully!
```

---

## ⚙️ Setup & Installation

Follow these steps to set up and run the project locally on your machine.

### 📋 Prerequisites
* **Java Development Kit (JDK)**: Version 11 or higher.
* **MySQL Server**: Installed and running locally.
* **MySQL Connector/J (JDBC Driver)**: Downloaded and added to your build classpath.

### 🗄️ Database Setup
1. Open your MySQL client (Command Line, Workbench, etc.).
2. Execute the schema script provided in [db_setup.sql](file:///c:/Users/Gauri_Dixit/Desktop/Library_Management_System/db_setup.sql):
   ```sql
   source /path/to/db_setup.sql;
   ```
   *This will create the database `library_db` and establish the `books`, `members`, and `transactions` tables.*

### ✏️ Configure Connection
Update the MySQL username and password in [DatabaseManager.java](file:///c:/Users/Gauri_Dixit/Desktop/Library_Management_System/src/DatabaseManager.java#L7-L8) to match your local SQL credentials:
```java
private static final String URL = "jdbc:mysql://localhost:3306/library_db";
private static final String USER = "your_username"; // Default: root
private static final String PASSWORD = "your_password"; // Default: root
```

### 🔨 Compilation & Execution

#### Command Line:
Navigate to the root directory and compile the java files:
```bash
# Create target directory for compilation output
mkdir -p target/classes

# Compile all source files (assuming mysql-connector.jar is in the classpath)
javac -d target/classes -cp "path/to/mysql-connector-java.jar" src/*.java

# Run the system
java -cp "target/classes:path/to/mysql-connector-java.jar" LibrarySystem
```
*Note: Replace `path/to/mysql-connector-java.jar` with the actual absolute path to your downloaded MySQL JDBC driver jar. Replace `:` with `;` on Windows.*

#### IDE (Eclipse / IntelliJ IDEA / VS Code):
1. Import the project folder as a Java Project.
2. Add the MySQL Connector JAR to the project's external libraries (Referenced Libraries).
3. Run the main class `LibrarySystem.java`.

---

## 🤝 Contributing

Contributions make the open-source community an amazing place to learn, inspire, and create.
1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📄 License
Distributed under the MIT License. See [LICENSE](https://opensource.org/licenses/MIT) for more information.

<!-- Repository maintained by GauriDixit-30 -->
