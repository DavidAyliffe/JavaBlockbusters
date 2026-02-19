# 🎬 JavaBlockbusters — Sakila Database Manager

A **JavaFX desktop application** for managing a movie rental store database. Built with Java 21, JavaFX 21, and MySQL, this app provides a modern GUI to browse films, manage customers and staff, and view business analytics — all powered by the classic Sakila-style database schema.

---

## ✨ Features

### 📊 Dashboard
- **Summary cards** showing total revenue, inventory count, and overdue rentals at a glance
- **Interactive charts** — bar charts for revenue by category and store, pie chart for films by rating, and most rented films
- **Data tables** — top paying customers, overdue rental details, and stock levels per store
- Fully asynchronous data loading for a smooth, responsive UI

### 🎥 Film Browser
- Visual **card grid layout** with color-coded thumbnails for every film
- **Real-time search** — filter films instantly as you type
- **Film detail dialogs** — click any card to view full film information
- **Add new films** directly from the browser

### 👥 Customer Management
- Sortable **table view** with ID, name, email, city, country, phone, active status, and store
- **Add** new customers with full address details (auto-creates city/country records as needed)
- **Remove** customers with referential integrity protection (warns if rental/payment records exist)

### 🧑‍💼 Staff Management
- Table view showing staff details including username and assigned store
- **Add/remove** staff members with the same address and integrity safeguards as customers

---

## 🛠️ Tech Stack

| Component       | Technology                  |
|-----------------|-----------------------------|
| **Language**    | Java 21                     |
| **UI Framework**| JavaFX 21.0.5               |
| **Database**    | MySQL 8+                    |
| **DB Driver**   | MySQL Connector/J 9.2.0     |
| **Build Tool**  | Apache Maven                |

---

## 📁 Project Structure

```
src/main/java/com/sakila/
├── App.java                        # 🚀 Application entry point
├── db/
│   ├── Database.java               # 🔌 Connection pool & config loader
│   ├── FilmDao.java                # 🎞️ Film CRUD operations
│   ├── CustomerDao.java            # 👥 Customer CRUD operations
│   ├── StaffDao.java               # 🧑‍💼 Staff CRUD operations
│   └── DashboardDao.java           # 📊 Dashboard analytics queries
├── model/
│   ├── Film.java                   # 🎬 Film entity
│   ├── Customer.java               # 👤 Customer entity
│   ├── Staff.java                  # 🧑 Staff entity
│   └── DashboardStats.java         # 📈 Dashboard data container
└── ui/
    ├── MainLayout.java             # 🖼️ Root layout with sidebar navigation
    ├── Sidebar.java                # 📌 Navigation sidebar
    ├── DashboardView.java          # 📊 Dashboard with charts & tables
    ├── FilmBrowserView.java        # 🎥 Film card grid with search
    ├── FilmDetailDialog.java       # 🔍 Film detail popup
    ├── FilmFormDialog.java         # ➕ New/edit film form
    ├── CustomerView.java           # 👥 Customer table view
    ├── CustomerFormDialog.java     # ➕ New customer form
    ├── StaffView.java              # 🧑‍💼 Staff table view
    └── StaffFormDialog.java        # ➕ New staff form
```

---

## 🚀 Getting Started

### Prerequisites

- **Java 21** or later
- **Maven 3.8+**
- **MySQL 8+** with a Blockbusters/Sakila-style database

### 1️⃣ Clone the repository

```bash
git clone https://github.com/DavidAyliffe/JavaBlockbusters.git
cd JavaBlockbusters
```

### 2️⃣ Configure the database

Copy the example config and fill in your credentials:

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

Edit `db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/blockbusters
db.user=root
db.password=your_password_here
```

### 3️⃣ Build and run

```bash
mvn clean javafx:run
```

The application window will open at **1200×800** with the sidebar navigation ready to go.

---

## 📸 Views Overview

| View          | Description                                                        |
|---------------|--------------------------------------------------------------------|
| 📊 Dashboard  | Revenue, inventory stats, charts, and tables                       |
| 🎥 Films      | Card-based film browser with search and CRUD                       |
| 👥 Customers  | Tabular customer management with add/remove                        |
| 🧑‍💼 Staff     | Staff member management with store assignments                     |

---

## ⚙️ Configuration

All database settings are loaded from `src/main/resources/db.properties`:

| Property      | Description                          | Example                                    |
|---------------|--------------------------------------|--------------------------------------------|
| `db.url`      | JDBC connection URL                  | `jdbc:mysql://localhost:3306/blockbusters`  |
| `db.user`     | Database username                    | `root`                                     |
| `db.password` | Database password                    | `your_password`                             |

> ⚠️ **Note:** `db.properties` is excluded from version control via `.gitignore` to protect credentials. Use `db.properties.example` as a template.

---

## 📄 License

This project is for educational purposes.
