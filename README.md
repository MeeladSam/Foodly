# Foodly 🍔

**Smart Food Delivery Management System — Software Engineering | Phase 2**

[![CI/CD](https://github.com/YazzAndMelad/SFDMSapp/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/YazzAndMelad/SFDMSapp/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=MeeladSam_SFDMSapp&metric=alert_status)](https://sonarcloud.io/project/overview?id=MeeladSam_SFDMSapp)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=MeeladSam_SFDMSapp&metric=coverage)](https://sonarcloud.io/project/overview?id=MeeladSam_SFDMSapp)
![Java 23](https://img.shields.io/badge/Java-23-orange)

Foodly is a Java desktop application that simulates a food delivery platform, from restaurant browsing and checkout to order management, driver assignment, payments and delivery tracking. It was developed for the Software Engineering course at **An-Najah National University** using Java Swing, layered architecture and object-oriented design patterns.

## Features

| Customer | Manager & delivery operations |
| --- | --- |
| Registration and login | Restaurant management |
| Restaurant browsing, search and menus | Order confirmation and status management |
| Shopping cart and checkout | Manual and simulated order processing |
| Standard, express and scheduled orders | Automatic and manual driver assignment |
| Cash payments, discounts and delivery fees | Driver availability and trip management |
| Live order tracking and in-app notifications | Sales and system statistics |

Foodly also supports optional SMTP email notifications for customer registration, order placement and completed deliveries. The application includes demonstration data and uses shared in-memory storage; data is not persisted across application restarts.

## Business Rules

- Customer registration requires a non-blank name, a valid email address and a password of at least eight characters.
- An order must contain at least one available menu item from the selected restaurant, with a valid positive quantity.
- The restaurant must be open, the delivery address must be valid, and the order must satisfy its delivery radius and minimum order value.
- Scheduled orders must be placed for a time within the next 24 hours.
- The order lifecycle follows: `PENDING → CONFIRMED → PREPARING → READY → OUT_FOR_DELIVERY → DELIVERED`. Only pending orders can be cancelled.
- A manager chooses manual or simulated processing when confirming an order.
- Drivers must be available and eligible for the trip distance and item load. An order cannot have more than one assigned driver.
- Cash payment must cover the order total; duplicate payments and payments for cancelled orders are rejected.
- Restaurants with historical orders cannot be deleted, preserving existing order references.
- Real SMTP notifications are opt-in and restricted to the configured test recipient.

## Architecture & Design Patterns

```mermaid
flowchart TD
    UI[Presentation] --> S[Service]
    S --> P[Persistence]
    S --> D[Domain]
    P --> D
    S --> ST[Strategy]
    D --> O[Observer interfaces]
    S --> O
```

| Package | Responsibility |
| --- | --- |
| `presentation` | Swing frames, dialogs and reusable GUI components |
| `service` | Authentication, orders, pricing, payments, driver assignment and notifications |
| `domain` | Business entities, order types, driver types and value objects |
| `persistence` | Repositories and shared in-memory database |
| `strategy` | Interchangeable pricing, discount, delivery fee and driver selection algorithms |
| `observer` | Interfaces for order-status and driver-assignment events |

- **Strategy:** Encapsulates pricing, discounts, delivery fees and driver selection algorithms.
- **Observer:** Notifies relevant services when order status or driver assignments change.
- **Inheritance and polymorphism:** Models multiple order and driver types.
- **Dependency injection:** Supports testable services, including clock and email sender abstractions.

## Phase 2 — Refactoring & Code Quality

| Code smell | Refactoring approach | Main location |
| --- | --- | --- |
| Duplicated Code | Extract Method | `DriverAssignmentService` |
| Long Method | Extract Method | `OrderService.createOrder()` |
| Primitive Obsession | Replace Primitive with Value Object | `Email`, `User`, `AuthService`, `UserRepository` |
| Regex Backtracking (S8786) | Replace regex with linear-time string checks | `AuthService`, `Email` |
| Field Shadowing (S2387) | Rename Field | `FoodlyUI.Surface` |

Additional fixes address six synchronization findings (S2886) in `Order` and `Payment`. Phase 2 also introduces SMTP notifications and expands automated tests.

### Verified results — Phase 2 baseline vs. final refactoring build

| Metric | Before | After |
| --- | ---: | ---: |
| Open SonarCloud issues | 8 | 0 |
| Reliability | C | A |
| Maintainability | A | A |
| Security | A | A |
| Security hotspots | 0 | 0 |
| Duplication | 0.0% | 0.0% |
| SonarCloud coverage | 92.2% | 89.3% |
| Passing tests | 251 | 262 |
| Quality Gate | Passed | Passed |

Final JaCoCo results: **93% instruction coverage** and **84% branch coverage** (56 measured classes). The Swing presentation package is excluded from coverage and SonarCloud duplication analysis. SonarCloud combines line and condition coverage into its coverage metric. These figures describe the measured scope and the verified Phase 2 results, not a guarantee of defect-free software.

- [SonarCloud dashboard](https://sonarcloud.io/project/overview?id=MeeladSam_SFDMSapp)
- [Verified Phase 2 CI run (#36)](https://github.com/YazzAndMelad/SFDMSapp/actions/runs/50208578077)
- [GitHub Actions workflows](https://github.com/YazzAndMelad/SFDMSapp/actions)

## Getting Started

### Prerequisites

- JDK 23
- Apache Maven
- Git
- A Java IDE (Eclipse or IntelliJ IDEA) recommended for running the GUI

### Clone & build

```bash
git clone https://github.com/YazzAndMelad/SFDMSapp.git
cd SFDMSapp/smar-food-delivery-system
mvn clean verify
```

### Run the desktop application

1. Import `smar-food-delivery-system` as an existing Maven project in your IDE.
2. Select JDK 23 as the project SDK and resolve Maven dependencies.
3. Run the `main` method in `presentation.LoginFrame` as a Java application.
4. Register a customer account or use the application’s available demonstration data.

The application runs locally; an external database or SMTP account is not required for the default configuration.

## Optional Email Notifications

Real email delivery is disabled by default. To enable the Gmail SMTP demonstration, set these environment variables in your local run configuration:

| Environment variable | Purpose |
| --- | --- |
| `FOODLY_SMTP_USER` | Gmail sender address |
| `FOODLY_SMTP_PASSWORD` | Sender's Gmail app password |
| `FOODLY_EMAIL_TEST_RECIPIENT` | Authorized test recipient address |

Add this VM argument to the Java application's run configuration:

```text
-Dfoodly.email.enabled=true
```

The SMTP sender uses authenticated STARTTLS on port 587 and restricts delivery to the configured test recipient. Never commit passwords or real credentials to GitHub. Unit tests use injected/mocked dependencies instead of requiring a live mail server.

## Testing, CI/CD & Documentation

Run the test suite and generate the JaCoCo coverage report:

```bash
mvn clean verify
```

Open the generated report at `target/site/jacoco/index.html` (relative to the Maven module).

GitHub Actions builds the project using Java 23, runs the tests, executes SonarCloud analysis and uploads the Maven JAR artifact. JUnit 5 and Mockito support automated testing, and JaCoCo measures code coverage.

Generated Java API documentation is included in [`smar-food-delivery-system/doc/`](smar-food-delivery-system/doc/). Open `doc/index.html` locally after cloning the repository. `PricingService` is the fully documented example class.

Detailed before-and-after refactoring examples, SonarCloud and JaCoCo screenshots, and UML class diagrams are included in the separately submitted Phase 2 report.

## Project Structure

```text
SFDMSapp/
├── .github/workflows/ci.yml
├── .gitattributes             # Excludes generated docs from language statistics
├── README.md
└── smar-food-delivery-system/
    ├── pom.xml
    ├── doc/                    # Generated Javadoc
    └── src/
        ├── main/
        │   ├── java/
        │   │   ├── domain/
        │   │   ├── observer/
        │   │   ├── persistence/
        │   │   ├── presentation/
        │   │   ├── service/
        │   │   └── strategy/
        │   └── resources/
        └── test/java/          # JUnit and Mockito tests
```

## Technologies

Java 23 · Java Swing · Maven · JUnit 5 · Mockito · JaCoCo · Jakarta Mail (Angus) · SonarCloud · GitHub Actions · IntelliJ IDEA / Eclipse

## Future Improvements

- Persistent database storage for customers, orders and payments.
- A dedicated driver interface and real-time location tracking.
- Online payment integration.
- Broader automated GUI and integration testing.

## Team

| Student | Student ID |
| --- | --- |
| Melad Sam | 12323283 |
| Yazan Dalbah | 12427828 |

**Course:** Software Engineering — An-Najah National University  
**Instructor:** Dr. Haya Sama’neh  
**Submission:** Phase 2, December 2026
