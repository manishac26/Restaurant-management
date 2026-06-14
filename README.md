# Restaurant Management System

A production-quality desktop application built with Java Swing and MySQL, featuring a Subscription and Loyalty program.

## 🚀 Features

- **Authentication**: Role-based access (Admin, Manager, Cashier).
- **Dashboard**: Real-time overview of revenue, orders, and active subscriptions.
- **Customer Management**: Full CRUD with searchable history.
- **Menu Management**: Organized food categories and items with availability control.
- **Subscription Module**: Silver, Gold, and Platinum plans with automated expiry tracking.
- **Loyalty Program**: Integrated reward points system (earn/redeem on purchases).
- **Order Processing (POS)**: Multi-item cart, subscription-based discounts, and GST calculation.
- **Billing**: Payment tracking (Cash, Card, UPI) and professional invoice generation.
- **Reports**: Sales analytics, revenue trends, and top-selling items.
- **Notifications**: Automated alerts for expiring subscriptions.

## 🛠️ Tech Stack

- **Language**: Java 17
- **UI**: Java Swing with FlatLaf
- **Database**: MySQL 8.0
- **Build Tool**: Maven
- **Driver**: JDBC (MySQL Connector/J)

## ⚙️ Setup Instructions

### 1. Database Configuration
1. Open your MySQL client (Workbench or CLI).
2. Execute the script found in `sql/schema.sql`. This will create the `restaurant_management` database and populate it with initial data (roles, plans, admin user).
3. Open `src/main/resources/database.properties` and update your MySQL credentials:
   ```properties
   db.url=jdbc:mysql://localhost:3306/restaurant_management
   db.user=your_username
   db.password=your_password
   ```

### 2. Building the Project
Navigate to the root directory and run:
```bash
mvn clean install
```

### 3. Running the Application
Run the `Main.java` file from your IDE or use the following command:
```bash
mvn exec:java -Dexec.mainClass="com.restaurant.Main"
```

## 🔐 Default Credentials
- **Username**: `admin`
- **Password**: `admin123`

## 🧪 Testing
Run the automated test suite using:
```bash
mvn test
```

## 📁 Project Structure
- `com.restaurant.config`: Database connection logic.
- `com.restaurant.dao`: Data Access Objects (JDBC implementation).
- `com.restaurant.model`: Core data entities (Java Beans).
- `com.restaurant.service`: Business logic layer.
- `com.restaurant.ui`: Swing panels and frames.
- `com.restaurant.util`: Utility classes (Session management).
