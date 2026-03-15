# Smart Shared Expense Manager

A full-stack web application for managing shared expenses in groups — trips, flat expenses, team outings, and more.

---

## Tech Stack

| Layer      | Technology                    |
|------------|-------------------------------|
| Backend    | Java 17, Spring Boot 3.2      |
| ORM        | Spring Data JPA + Hibernate   |
| Database   | H2 (dev) / PostgreSQL (prod)  |
| REST API   | Spring MVC                    |
| Frontend   | Vanilla HTML/CSS/JS           |

---

## Project Structure

```
expense-manager/
├── pom.xml
├── frontend/
│   └── index.html                     ← Standalone UI (open in browser)
└── src/main/java/com/expensemanager/
    ├── SmartExpenseManagerApplication.java
    ├── model/
    │   ├── Group.java
    │   ├── Member.java
    │   ├── Expense.java
    │   └── ExpenseSplit.java
    ├── dto/
    │   └── DTOs.java                  ← GroupDTO, ExpenseDTO, SettlementDTO
    ├── repository/
    │   ├── GroupRepository.java
    │   ├── MemberRepository.java
    │   ├── ExpenseRepository.java
    │   └── ExpenseSplitRepository.java
    ├── service/
    │   ├── GroupService.java
    │   ├── ExpenseService.java
    │   └── SettlementService.java     ← Debt simplification algorithm
    ├── controller/
    │   ├── GroupController.java
    │   ├── ExpenseController.java
    │   └── SettlementController.java
    └── config/
        ├── CorsConfig.java
        ├── GlobalExceptionHandler.java
        └── DataSeeder.java            ← Seeds 2 groups with sample data
```

---

## Running the Backend

### Prerequisites
- Java 17+
- Maven 3.8+

### Steps

```bash
cd expense-manager
mvn spring-boot:run
```

The server starts at **http://localhost:8080**

H2 Console available at: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:expensedb`
- Username: `sa`, Password: (blank)

---

## Running the Frontend

### Option A — Standalone (Mock mode, no backend needed)
Just open `frontend/index.html` in any browser. The UI uses built-in mock data.

### Option B — Connected to live backend
1. Start the backend (above)
2. In `frontend/index.html`, find:
   ```js
   let mockMode = true;
   ```
3. Change it to:
   ```js
   let mockMode = false;
   ```
4. Open `frontend/index.html` in your browser

---

## REST API Reference

### Groups
| Method | Endpoint           | Description           |
|--------|--------------------|-----------------------|
| GET    | /api/groups        | List all groups       |
| POST   | /api/groups        | Create group          |
| GET    | /api/groups/{id}   | Get group by ID       |
| PUT    | /api/groups/{id}   | Update group          |
| DELETE | /api/groups/{id}   | Delete group          |

### Members
| Method | Endpoint                              | Description         |
|--------|---------------------------------------|---------------------|
| GET    | /api/groups/{id}/members              | List members        |
| POST   | /api/groups/{id}/members              | Add member          |
| DELETE | /api/groups/{id}/members/{memberId}   | Remove member       |

### Expenses
| Method | Endpoint                                | Description                    |
|--------|-----------------------------------------|--------------------------------|
| GET    | /api/groups/{id}/expenses               | List expenses (filter by cat/date) |
| POST   | /api/groups/{id}/expenses               | Add expense                    |
| GET    | /api/groups/{id}/expenses/{expId}       | Get expense                    |
| DELETE | /api/groups/{id}/expenses/{expId}       | Delete expense                 |

Query params for GET expenses:
- `?category=FOOD` (FOOD, TRANSPORT, ACCOMMODATION, etc.)
- `?startDate=2024-01-01&endDate=2024-12-31`

### Settlement
| Method | Endpoint                       | Description                          |
|--------|--------------------------------|--------------------------------------|
| GET    | /api/groups/{id}/settlement    | Get member balances + optimal settlement transactions |

---

## Sample API Requests

### Create a group
```bash
curl -X POST http://localhost:8080/api/groups \
  -H "Content-Type: application/json" \
  -d '{"name":"Goa Trip","description":"Friends trip","category":"TRIP"}'
```

### Add expense with equal split
```bash
curl -X POST http://localhost:8080/api/groups/1/expenses \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Hotel",
    "amount": 12000,
    "category": "ACCOMMODATION",
    "paidByMemberId": 1,
    "splitType": "EQUAL",
    "memberIds": [1, 2, 3, 4]
  }'
```

### Get settlement
```bash
curl http://localhost:8080/api/groups/1/settlement
```

---

## Settlement Algorithm

The settlement service uses a **greedy debt-simplification algorithm** to minimize the number of payment transactions:

1. Calculate each member's **net balance**:
   - `+` for money they paid for others
   - `−` for money they owe others
2. Separate into **creditors** (positive balance) and **debtors** (negative balance)
3. Use a **max-heap / min-heap** matching approach:
   - Match the largest creditor with the largest debtor
   - Transfer the minimum of their absolute balances
   - Repeat until all balances are zero

This guarantees the minimum number of transactions to settle all debts.

---

## Production Configuration (PostgreSQL)

Update `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/expensedb
spring.datasource.username=youruser
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=false
```
