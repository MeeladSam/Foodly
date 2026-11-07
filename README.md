# 🍔 Foodly

### Smart Food Delivery Management System — Phase 1

Foodly is a Java-based desktop application developed as part of the **Software Engineering course at An-Najah National University**.

The project aims to simulate a real-world food delivery platform by integrating restaurant browsing, customer orders, delivery management, payment processing, and administrative operations into a single application.

Built using **Java 23 and Java Swing**, Foodly follows object-oriented design principles, a layered architecture, and established software design patterns to ensure maintainability, flexibility, and testability.

## 🚀 Key Features

### 🛒 Customer

- Browse restaurants and explore their menus.
- View food items, prices, and availability.
- Manage shopping carts and place orders.
- Track orders through different processing stages.

### 🚗 Delivery Management

- Support multiple driver types: cars, motorcycles, bicycles, and electric vehicles.
- Assign drivers to delivery orders.
- Calculate delivery fees based on delivery conditions.
- Manage driver availability and delivery operations.

### 💳 Orders & Payments

- Manage the complete order lifecycle.
- Validate order status transitions.
- Process cash payments and calculate change.
- Maintain order and payment records.

### 📊 Manager Dashboard

- View and manage restaurant information.
- Monitor total orders, restaurants, and drivers.
- Track delivered and cancelled orders.
- Display delivered food sales and system statistics.

### ⚙️ Additional Functionality

- Flexible pricing and discount strategies.
- Express delivery and dynamic pricing logic.
- Order status notifications using the Observer pattern.
- Sample data for testing and demonstration.

## 🛠️ Technologies & Tools

| Technology     | Purpose                                 |
| -------------- | --------------------------------------- |
| Java 23        | Core application development            |
| Java Swing     | Desktop graphical interface             |
| Apache Maven   | Build and dependency management         |
| JUnit 5        | Unit testing                            |
| Mockito        | Mocking dependencies                    |
| JaCoCo         | Code coverage analysis                  |
| Git & GitHub   | Version control and collaboration       |
| GitHub Actions | Automated CI/CD                         |
| SonarCloud     | Static code analysis and quality checks |

## 🏗️ Project Architecture

Foodly follows a layered architecture to separate responsibilities and improve code organization.

| Layer        | Responsibility                             |
| ------------ | ------------------------------------------ |
| Presentation | User interfaces and interactions           |
| Service      | Business logic and application operations  |
| Persistence  | Repositories and in-memory data management |
| Domain       | Core business entities and validation      |

The project also applies important software design principles and patterns, including:

- **Strategy Pattern:** Used for interchangeable pricing, discount, delivery fee, and driver selection algorithms.
- **Observer Pattern:** Supports notifications for order status changes and driver assignments.
- **Inheritance & Polymorphism:** Used to represent different delivery driver types.
- **Separation of Concerns:** Keeps business logic independent from the graphical interface.

## 📦 Demo Data

Phase 1 includes predefined data to demonstrate application functionality and populate the manager dashboard.

| Data                | Count |
| ------------------- | ----: |
| Restaurants         |    10 |
| Drivers             |    16 |
| Menu Items          |    48 |
| Demo Customers      |    50 |
| Demo Orders         |   200 |
| Successful Payments |    40 |

The demo orders cover different processing stages, including pending, confirmed, preparing, ready, and delivered orders.

**Note:** The application currently uses in-memory storage. Data is not permanently saved between application restarts.

## 🖥️ User Interface

Foodly features a graphical desktop interface with consistent styling, restaurant images, food menus, and interactive components.

The application includes interfaces for customer activities, restaurant browsing, order operations, and administrative management.

The manager dashboard also provides an overview of key system statistics.

## 🧪 Testing & Quality Assurance

Automated testing is an essential part of the Foodly development process.

The project uses **JUnit 5** and **Mockito** to validate business logic, order processing, payment operations, driver assignment, repositories, and pricing strategies.

### Latest Verified Test Results

| Metric       |    Result |
| ------------ | --------: |
| Total Tests  |       251 |
| Passed       |       251 |
| Failed       |         0 |
| Errors       |         0 |
| Build Status | ✅ SUCCESS |

Additionally:

- **JaCoCo** generates automated code coverage reports.
- **GitHub Actions** runs automated build and test checks.
- **SonarCloud** performs static analysis and evaluates code quality.
- Pull requests are reviewed and checked before integration into the main branch.

## ⚙️ Installation & Setup

### Requirements

- JDK 23
- Eclipse IDE or another Java IDE
- Apache Maven
- Git

### Clone the Repository

```bash
git clone https://github.com/MeeladSam/SFDMSapp.git
cd SFDMSapp/smar-food-delivery-system
```

### Run the Application

1. Open Eclipse.
2. Import the project as an **Existing Maven Project**.
3. Ensure JDK 23 is configured.
4. Allow Maven to download dependencies.
5. Run the application's main entry point as a Java Application.

### Run Automated Tests

```bash
mvn clean verify
```

Alternatively, use **Eclipse → Run As → Maven build** with the goal `clean verify`.

The JaCoCo HTML coverage report is generated at:

```text
target/site/jacoco/index.html
```

## 📁 Project Structure

```text
SFDMSapp/
├── README.md
└── smar-food-delivery-system/
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/
        │   │   ├── domain/
        │   │   ├── presentation/
        │   │   ├── service/
        │   │   ├── persistence/
        │   │   ├── strategy/
        │   │   └── observer/
        │   └── resources/
        │       └── images/
        └── test/
            └── java/
```

## 📌 Development Status

**Phase 1 — Core Application Development**

This phase focuses on implementing the main food delivery functionality, developing the graphical interface, organizing the application architecture, applying software design patterns, and establishing an automated testing and code quality workflow.

The current implementation provides a functional desktop application with demonstration data and an in-memory persistence system.

---

MeladSam 12323283 
Yazan Dalbah 12427828

