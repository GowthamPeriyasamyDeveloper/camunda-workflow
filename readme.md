# Camunda Workflow Application

[![CI](https://github.com/GowthamPeriyasamyDeveloper/camunda-workflow/actions/workflows/ci.yml/badge.svg)](https://github.com/GowthamPeriyasamyDeveloper/camunda-workflow/actions/workflows/ci.yml)

A hands-on **learning project** for **Camunda 7** (embedded BPM engine) with **Spring Boot**.
It implements three small workflows — **Expense Approval**, **Basic Loan Approval** and
**Enterprise Loan Approval** — to build a solid foundation in BPMN and the Camunda Java API,
and to serve as a quick revision guide before interviews.

> 📌 Short on time? Jump to [Concepts Covered](#-concepts-covered) and
> [Interview Quick Revision](#-interview-quick-revision).

## 🎯 Project Overview

What the project demonstrates:

- Exclusive gateways driven by process variables (amount, credit score, approval flag)
- Service tasks implemented as Spring-bean `JavaDelegate`s
- User tasks completed via Camunda Tasklist **or** a custom REST API
- Task and execution listeners that keep a JPA business record in sync with the process
- Process unit tests with `camunda-bpm-assert`

**Key Technologies:**
- **Java 17**
- **Spring Boot 2.7.18**
- **Camunda BPM 7.19.0**
- **Spring Data JPA** (persists business records: loan applications, expense claims)
- **springdoc-openapi / Swagger UI** (interactive, self-documenting API)
- **PostgreSQL** (with H2 support for development)
- **Maven**, **GitHub Actions** (CI: build + tests on every push/PR)

### Project Structure

```
src/main/java/io/github/gowtham/camunda_workflow/
├── controller/   REST endpoints: start processes, manage tasks, query business records
├── delegate/     JavaDelegates behind BPMN service tasks (credit check, verify, disburse)
├── listener/     Task/execution listeners that update business records
├── domain/       JPA entities (LoanApplication, ExpenseClaim) + status enums
├── dto/          Request/response objects
├── repository/   Spring Data JPA repositories
├── service/      Business logic for the persisted records
└── config/       OpenAPI (Swagger) configuration
src/main/resources/
├── processes/    BPMN files (auto-deployed by the Camunda Spring Boot starter)
└── application*.yml   Base config + dev (H2) / prod (PostgreSQL) profiles
src/test/java/    Process tests (camunda-bpm-assert) + persistence test
```

---
## 📊 Workflow Processes

### 1. Expense Approval Process (`expense-approval-process.bpmn`)

**Flow:**
```
Start → Manager Approval → Amount Gateway → (Finance Approval OR Director Approval) → End
```

**Details:**
- **Manager Approval**: Initial expense approval by manager (user task)
- **Amount Gateway**: Conditional split based on expense amount
  - If `amount ≤ 5000`: Routes to Finance Approval
  - If `amount > 5000`: Routes to Director Approval
- **Finance Approval**: Reviews and approves expenses ≤ 5000
- **Director Approval**: Reviews and approves expenses > 5000
- **End Event**: Expense approval process completes
- **Task listener** (`expenseOutcomeListener`, on `complete`): updates the `ExpenseClaim` status
- The gateway uses a **default flow** (Finance), so it never gets stuck when the condition is false

**Process Variables:**
- `employeeName` (String): Name of the employee submitting expense
- `amount` (Double): Expense amount

---

### 2. Loan Approval Process (`loan-approval-gateway.bpmn`)

**Flow:**
```
Start → Verify Applicant → Manager Approval → Approval Gateway → (Disburse Loan OR Reject) → End
```

**Details:**
- **Verify Applicant** (Service Task): Logs the applicant and sets `approved = true` (placeholder logic)
- **Manager Approval** (User Task): Manager reviews the loan; to reject, complete the task with `{"approved": false}`
- **Approval Gateway**: Routes based on approval decision
  - If `approved == true`: Routes to Disburse Loan
  - If `approved == false`: Routes to Rejected End event
- **Disburse Loan** (Service Task): Executes loan disbursement

**Process Variables:**
- `name` (String): Applicant name
- `approved` (Boolean): Approval decision flag

---

### 3. **Enterprise Loan Approval Process** (`loan-approval.bpmn`) ✅

**Flow:**
```
Start → Check Credit Score → Score Gateway → (Manual Review OR Auto Decline) → Approval Decision → (Approved OR Declined) → End
```

**Details:**
- **Check Credit Score** (Service Task): Validates applicant credit score using `${checkCreditDelegate}`
  - Generates a random credit score from 0 to 799 (`(int)(Math.random() * 800)`)
  - Sets the `creditScore` process variable
- **Score Gateway**: Conditional routing based on credit score
  - If `creditScore > 600`: Routes to Manual Review
  - Otherwise (**default flow**): Auto-declines the application
- **Manual Loan Review** (User Task): Assigned to **candidate group `underwriters`** — any member can claim it
- **Approval Decision Gateway**: Routes based on the `approved` variable set when completing the review
- **End Events**: Loan Approved or Loan Declined
- **Execution listeners**: `processStartListener` (process start) creates the `LoanApplication`
  record; `loanOutcomeListener` (on each end event) marks it `APPROVED` / `DECLINED`
- Started with a **business key** (the applicant name)

**Process Variables:**
- `applicantName` (String): Loan applicant name
- `creditScore` (Integer): Applicant credit score (0-799)
- `approved` (Boolean): Final approval decision

---

## 🚀 Prerequisites

Before running the application, ensure you have the following installed:

1. **Java Development Kit (JDK) 17+**
   ```bash
   java -version
   ```

2. **Apache Maven 3.8.0+**
   ```bash
   mvn -version
   ```

3. **PostgreSQL 12+** (or H2 for development)
   - PostgreSQL: Download from [postgresql.org](https://www.postgresql.org/download/)
   - Create a database: `camunda_db`

4. **Git** (for cloning the repository)

---

## 📋 Setup Instructions

### Step 1: Clone the Repository

```bash
git clone https://github.com/GowthamPeriyasamyDeveloper/camunda-workflow.git
cd camunda-workflow
```

### Step 2: Choose a Spring Profile

The application uses Spring profiles so that **no database credentials are stored in source control**.

| Profile | Database | When to use |
|---------|----------|-------------|
| `dev` (default) | In-memory **H2** | Local development & quick demos. Zero setup; data is wiped on restart. |
| `prod` | **PostgreSQL** | Persistent storage. Credentials come from environment variables. |

#### Option A: `dev` profile (default — nothing to configure)

Just run the app (see Step 4). It starts on H2 with the H2 console at
`http://localhost:8080/h2-console`.

#### Option B: `prod` profile (PostgreSQL)

1. **Create the database:**
   ```sql
   CREATE DATABASE camunda_db;
   ```

2. **Provide credentials via environment variables** (never hard-code them):

   **Windows (PowerShell):**
   ```powershell
   $env:SPRING_PROFILES_ACTIVE = "prod"
   $env:DB_URL      = "jdbc:postgresql://localhost:5432/camunda_db"
   $env:DB_USERNAME = "postgres"
   $env:DB_PASSWORD = "<your-password>"
   ```

   **Linux/macOS (Bash):**
   ```bash
   export SPRING_PROFILES_ACTIVE=prod
   export DB_URL=jdbc:postgresql://localhost:5432/camunda_db
   export DB_USERNAME=postgres
   export DB_PASSWORD=<your-password>
   ```

   The Camunda admin credentials can likewise be overridden with
   `CAMUNDA_ADMIN_USER` / `CAMUNDA_ADMIN_PASSWORD` (default `demo` / `demo`).

### Step 3: Build the Application

```bash
mvn clean install
```

### Step 4: Run the Application

```bash
mvn spring-boot:run
```

This starts on the default `dev` profile (H2). To run against PostgreSQL,
set the environment variables from Step 2 first, or pass the profile explicitly:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

Or run the compiled JAR:
```bash
java -jar target/camunda-workflow-0.0.1-SNAPSHOT.jar
```

The application will start on **http://localhost:8080**

### Running the Tests

The process tests use JUnit 5 + [camunda-bpm-assert](https://github.com/camunda/camunda-bpm-assert)
against an in-memory H2 engine — no database or running server required:

```bash
mvn test
```

---

## 🔌 API Endpoints

### Interactive API docs (Swagger UI)

Once the app is running, explore and **try every endpoint from the browser**:

| Resource | URL |
|----------|-----|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI 3 document (JSON) | http://localhost:8080/v3/api-docs |

The documentation is generated from the controllers by
[springdoc-openapi](https://springdoc.org/), so it always matches the code.
Endpoints are grouped by tag (Expense/Loan process, Tasks, and the loan/expense
query APIs). The reference below mirrors what Swagger UI shows.

### Expense Workflow

#### **POST /api/expense/start**
Starts a new expense approval process.

**Request Body:**
```json
{
  "employeeName": "John Doe",
  "amount": 7500
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/expense/start \
  -H "Content-Type: application/json" \
  -d '{"employeeName":"John Doe","amount":7500}'
```

**Response:**
```
Expense Process Started
```

**Process Flow:**
- Amount 7500 > 5000 → Routes to Director Approval
- Amount 3000 ≤ 5000 → Routes to Finance Approval

---

### Loan Workflow

#### **POST /api/loan/start**
Starts a new loan approval process (basic workflow).

**Request Parameters:**
| Parameter | Type   | Required | Description        |
|-----------|--------|----------|--------------------|
| name      | String | Yes      | Applicant full name |

**cURL Example:**
```bash
curl -X POST "http://localhost:8080/api/loan/start?name=Jane+Smith"
```

**Response:**
```
Process Started
```

**Process Flow:**
1. Applicant verification (via `VerifyApplicantDelegate`)
2. Manager approval task
3. Approval decision gateway
4. Loan disbursal (if approved)

---

#### **POST /api/loan/enterprise/start**
Starts the enterprise loan approval process with credit score validation.

**Request Parameters:**
| Parameter | Type   | Required | Description           |
|-----------|--------|----------|-----------------------|
| applicantName | String | Yes   | Loan applicant name   |

**cURL Example:**
```bash
curl -X POST "http://localhost:8080/api/loan/enterprise/start?applicantName=Siva"
```

**Response:**
```
Process started! ID: <process-instance-id>
```

**Process Flow:**
1. Credit score validation (via `CheckCreditDelegate`)
2. Score-based gateway routing
   - If score > 600: Manual review by loan officer
   - If score ≤ 600: Automatic decline
3. Final approval/rejection decision
4. Process completion

**Example Response:**
```
Process started! ID: aaffc205-17e1-11eb-adc1-0242ac120002
```

---

### Task Management API

Drive user tasks (approve / reject) over REST without opening the Camunda
Tasklist UI.

#### **GET /api/tasks**
List open user tasks, newest first. Optionally filter by process instance.

```bash
curl http://localhost:8080/api/tasks
curl "http://localhost:8080/api/tasks?processInstanceId=<id>"
```

**Response:**
```json
[
  {
    "id": "6bdb128f-...",
    "name": "Manager Approval",
    "assignee": null,
    "processInstanceId": "6bd8a188-...",
    "processDefinitionId": "expense-approval-process:1:...",
    "taskDefinitionKey": "managerApproval",
    "created": "2026-01-01T10:00:00.000+00:00"
  }
]
```

#### **GET /api/tasks/{id}**
Fetch a single task by id (404 if not found).

```bash
curl http://localhost:8080/api/tasks/<taskId>
```

#### **GET /api/tasks/{id}/variables**
Return the process variables visible to a task.

```bash
curl http://localhost:8080/api/tasks/<taskId>/variables
```

#### **POST /api/tasks/{id}/complete**
Complete a task, optionally setting variables that drive the next gateway.

```bash
# Approve a loan review
curl -X POST http://localhost:8080/api/tasks/<taskId>/complete \
  -H "Content-Type: application/json" \
  -d '{"approved": true}'
```

Returns **404** if the task does not exist (or was already completed).

#### **POST /api/tasks/{id}/claim?userId={user}**
Assign a task to a user.

```bash
curl -X POST "http://localhost:8080/api/tasks/<taskId>/claim?userId=demo"
```

**Example: drive an expense end-to-end via REST**
```bash
# 1. Start (amount > 5000 routes to Director)
curl -X POST http://localhost:8080/api/expense/start \
  -H "Content-Type: application/json" -d '{"employeeName":"Alice","amount":7500}'

# 2. Find the Manager Approval task and complete it
curl http://localhost:8080/api/tasks
curl -X POST http://localhost:8080/api/tasks/<managerTaskId>/complete \
  -H "Content-Type: application/json" -d '{}'

# 3. The token moves to Director Approval — complete it to finish
curl http://localhost:8080/api/tasks
curl -X POST http://localhost:8080/api/tasks/<directorTaskId>/complete \
  -H "Content-Type: application/json" -d '{}'
```

---

### Business Query API

Beyond Camunda's own process state, the app persists **business records** to the
database via Spring Data JPA and keeps them in step with the workflow. This gives
a durable, queryable view of outcomes (e.g. "all approved loans") that outlives
the process instance.

| Entity | Table | Populated by | Status lifecycle |
|--------|-------|--------------|------------------|
| `LoanApplication` | `loan_application` | Enterprise loan process (`/api/loan/enterprise/start`) | `RECEIVED → UNDER_REVIEW → APPROVED` / `DECLINED` |
| `ExpenseClaim` | `expense_claim` | Expense process (`/api/expense/start`) | `SUBMITTED → UNDER_REVIEW → APPROVED` |

The records are updated automatically by process delegates and execution/task
listeners as each instance advances (credit check, approval, decline).

#### **GET /api/loans**
List loan applications, newest first. Optionally filter by status
(`RECEIVED`, `UNDER_REVIEW`, `APPROVED`, `DECLINED`).

```bash
curl http://localhost:8080/api/loans
curl "http://localhost:8080/api/loans?status=APPROVED"
```

**Response:**
```json
[
  {
    "id": 3,
    "applicantName": "Arjun",
    "processInstanceId": "5747994c-...",
    "creditScore": 785,
    "status": "UNDER_REVIEW",
    "createdAt": "2026-01-01T10:00:00Z",
    "updatedAt": "2026-01-01T10:00:00Z"
  }
]
```

#### **GET /api/loans/{id}**
Fetch one loan application by database id (404 if not found).

#### **GET /api/expenses**
List expense claims, newest first. Optionally filter by status
(`SUBMITTED`, `UNDER_REVIEW`, `APPROVED`).

```bash
curl http://localhost:8080/api/expenses
curl "http://localhost:8080/api/expenses?status=APPROVED"
```

#### **GET /api/expenses/{id}**
Fetch one expense claim by database id (404 if not found).

> Note: the basic loan process (`/api/loan/start`) is a minimal demo and is not
> persisted; only the enterprise loan process writes `LoanApplication` records.

---

## 🖥️ Camunda Web Interfaces

Once the application is running, you can access Camunda's web consoles:

### Camunda Cockpit
**URL:** http://localhost:8080/camunda/app/cockpit

**Features:**
- Monitor running process instances
- View process variables and execution history
- Debug process executions
- User dashboard

### Camunda Tasklist
**URL:** http://localhost:8080/camunda/app/tasklist

**Features:**
- Claim and complete user tasks
- View task details and process variables
- Filter tasks by status or assigned user

### Admin Console
**URL:** http://localhost:8080/camunda/app/admin

**Features:**
- User and group management
- Process application management
- System settings

**Default Credentials:**
```
Username: demo
Password: demo
```

---

## 📊 Database Schema

Camunda automatically creates its schema in whichever database the active profile uses
(H2 for `dev`, PostgreSQL for `prod`). Hibernate creates the business tables
(`loan_application`, `expense_claim`) alongside them.

**Inspecting the tables on the `dev` profile:** open http://localhost:8080/h2-console and
connect with JDBC URL `jdbc:h2:mem:camunda-db`, user `sa`, empty password.

Key Camunda tables:

### Runtime Tables (Active Processes)
- **act_ru_execution**: Current process executions and instances
- **act_ru_task**: User tasks waiting for completion
- **act_ru_variable**: Process and execution variables
- **act_ru_event_subscription**: Subscribed events

### History Tables (Audit Trail)
- **act_hi_procinst**: Historical process instance data
- **act_hi_taskinst**: Completed task records
- **act_hi_varinst**: Historical variable values
- **act_hi_detail**: Detailed audit information

### Useful Queries

**View running process instances:**
```sql
SELECT * FROM act_ru_execution WHERE parent_id_ IS NULL;
```

**View active user tasks:**
```sql
SELECT * FROM act_ru_task WHERE assignee_ IS NULL;
```

**View process variables:**
```sql
SELECT * FROM act_ru_variable;
```

**View historical process completions:**
```sql
SELECT * FROM act_hi_procinst WHERE end_time_ IS NOT NULL;
```

**View completed tasks:**
```sql
SELECT * FROM act_hi_taskinst;
```

---

## ⚙️ Configuration

### Application Properties (`application.yml`)

| Property | Default | Description |
|----------|---------|-------------|
| `spring.profiles.active` | `dev` (env `SPRING_PROFILES_ACTIVE`) | Selects H2 (`dev`) or PostgreSQL (`prod`) |
| `server.port` | 8080 (env `SERVER_PORT`) | Application server port |
| `camunda.bpm.admin-user.id` | demo (env `CAMUNDA_ADMIN_USER`) | Default admin username |
| `camunda.bpm.admin-user.password` | demo (env `CAMUNDA_ADMIN_PASSWORD`) | Default admin password |
| `camunda.bpm.filter.create` | All tasks | Creates a Tasklist filter showing all tasks |
| `camunda.bpm.metrics.enabled` | false | Process metrics tracking |
| `spring.jpa.hibernate.ddl-auto` | update | Hibernate manages the business tables |

Profile-specific settings:

| Property | `dev` (`application-dev.yml`) | `prod` (`application-prod.yml`) |
|----------|------------------------------|---------------------------------|
| `camunda.bpm.database.type` | `h2` | `postgres` |
| `spring.datasource.url` | `jdbc:h2:mem:camunda-db` | env `DB_URL` (default `jdbc:postgresql://localhost:5432/camunda_db`) |
| `spring.datasource.username` / `password` | `sa` / empty | env `DB_USERNAME` / `DB_PASSWORD` |

Tests use `src/test/resources/application-test.yml` with `history-level: full`, so
`camunda-bpm-assert` can inspect completed activities.

---

## 🧪 Testing the Workflows

### Test Expense Approval (Amount > 5000)

1. **Start process:**
   ```bash
   curl -X POST http://localhost:8080/api/expense/start \
     -H "Content-Type: application/json" \
     -d '{"employeeName":"Alice Johnson","amount":7500}'
   ```

2. **Open Camunda Tasklist:** http://localhost:8080/camunda/app/tasklist

3. **Complete "Manager Approval" task**

4. **Complete "Director Approval" task** (routed because amount > 5000)

5. **Verify completion** in Cockpit

---

### Test Loan Approval Workflow (Basic)

1. **Start process:**
   ```bash
   curl -X POST "http://localhost:8080/api/loan/start?name=Bob+Brown"
   ```

2. **Monitor in Cockpit:**
   - Verify Applicant task executes automatically
   - Observe `approved` variable set to `true`

3. **Open Tasklist and complete "Manager Approval"**

4. **System automatically:**
   - Routes to "Disburse Loan" service task
   - Logs "Loan disbursed!" message
   - Completes the process

---

### Test Enterprise Loan Approval Workflow (Credit-Based)

1. **Start process:**
   ```bash
   curl -X POST "http://localhost:8080/api/loan/enterprise/start?applicantName=John+Doe"
   ```

2. **Capture the process ID from response:**
   ```
   Process started! ID: 9e5f3b8a-a1c2-11ed-afa1-0242ac110002
   ```

3. **Open Camunda Cockpit:** http://localhost:8080/camunda/app/cockpit

4. **Monitor the process execution:**
   - Check Credit Score task executes automatically
   - Observe `creditScore` variable (0-799 random value)
   - Process routes based on score:
     - **Score > 600**: Routes to "Manual Loan Review" (user task, candidate group `underwriters`)
       - Claim and complete the review task (Tasklist "All tasks" filter, or the Task API)
       - Set `approved` variable to true/false, e.g.
         `curl -X POST http://localhost:8080/api/tasks/<taskId>/complete -H "Content-Type: application/json" -d '{"approved": true}'`
     - **Score ≤ 600**: Routes directly to "Loan Declined" end event (the gateway's default flow)

5. **Verify final outcome:**
   - If approved: Process completes with "Loan Approved" event
   - If declined: Process completes with "Loan Declined" event

---
## 📝 Available BPMN Processes

| Process ID | File | Description | Status |
|-----------|------|-------------|--------|
| `expense-approval-process` | expense-approval-process.bpmn | Multi-level expense approval with conditional routing based on amount | Active ✅ |
| `loan-process` | loan-approval-gateway.bpmn | Loan approval with verification and disbursement via delegates | Active ✅ |
| `loan-approval-enterprise` | loan-approval.bpmn | Advanced loan approval with credit score check and manual review | Active ✅ |

---

## 🧠 Concepts Covered

Use this table to map each Camunda concept to the place in the code where it's used.

| Concept | Where in this project | One-line takeaway |
|---------|----------------------|-------------------|
| Embedded engine + Spring Boot starter | `pom.xml`, `application.yml` | Engine runs inside the app, shares its DataSource and transactions; BPMN files in `processes/` auto-deploy |
| Service task via `JavaDelegate` | `delegate/CheckCreditDelegate` etc. | Synchronous Java code run by the engine thread |
| `delegateExpression` vs `class` | `camunda:delegateExpression="${checkCreditDelegate}"` | Expression resolves a **Spring bean** (dependency injection works); `class` creates a new instance |
| Exclusive (XOR) gateway | `amountGateway`, `Gateway_ScoreCheck`, `Gateway_Approval` | First outgoing flow whose condition is true is taken |
| Default flow | `default="flow3"`, `default="Flow_AutoDecline"` | Taken when no condition matches; without it the engine throws an exception |
| Process variables | `amount`, `creditScore`, `approved` | Passed at start or task completion and read by gateway conditions (JUEL `${...}`) |
| User task + candidate group | `Activity_ReviewLoan` (`underwriters`) | Task waits (wait state) until a user claims and completes it |
| Task API (`TaskService`) | `controller/TaskController` | `createTaskQuery()`, `claim()`, `complete(id, vars)` |
| Starting processes (`RuntimeService`) | `LoanController`, `ExpenseController` | `startProcessInstanceByKey(key, businessKey, vars)` |
| Business key | Enterprise loan (applicant name) | Your domain id on the instance, used for correlation and search |
| Task listener | `listener/ExpenseOutcomeListener` (`complete`) | Hooks into task lifecycle: create / assignment / complete / delete |
| Execution listener | `ProcessStartListener`, `LoanOutcomeListener` | Hooks into `start` / `end` / `take` of activities and the process |
| Engine state vs business data | `domain/`, `repository/`, `/api/loans` | Keep business records in your own tables; engine runtime data is deleted when the instance ends |
| Runtime vs history tables | `ACT_RU_*` vs `ACT_HI_*` | Runtime = active only; history = audit trail, depends on history level |
| Process testing | `src/test/...ProcessTest.java` | `camunda-bpm-assert`: `assertThat(pi).isWaitingAt("...")`, `.hasPassed(...)`, `.isEnded()` |

---

## 🎤 Interview Quick Revision

**What is a wait state? Where does a transaction end?**
The engine runs synchronously in the caller's thread until it reaches a wait state, such as
a user task, a message or timer event, or an async continuation. It then commits the
transaction. If a delegate throws an exception, everything since the last wait state is
rolled back.

**What do `asyncBefore` / `asyncAfter` do?**
They create a transaction boundary: the engine commits and the **job executor** continues
in another thread. This is used to isolate failing service tasks, enable retries, or return
quickly to the caller.

**What is an incident?**
A failed job that has run out of retries (default 3). It appears in Cockpit, where you can
fix the cause and retry.

**What is the difference between a `JavaDelegate` and an external task?**
A delegate runs inside the engine's JVM and transaction. An external task is published to a
topic; workers (any language) fetch and lock it, then complete it over REST. External tasks
are better for decoupling and scaling, and they are the main pattern in Camunda 8.

**What happens when a Java exception and a BPMN error occur?**
A Java exception rolls back the transaction or creates an incident; it is a technical
failure. Throwing `BpmnError` is caught by an error boundary event and modeled as a
business outcome.

**What is the difference between exclusive, parallel and inclusive gateways?**
An exclusive gateway takes one path. A parallel gateway takes all paths and its join waits
for all of them. An inclusive gateway takes every path whose condition is true, and its join
waits for the activated ones.

**What is the difference between an assignee, a candidate user and a candidate group?**
An assignee is the single owner of the task. Candidate users and groups can see the task and
claim it, which turns them into the assignee.

**What are the history levels?**
`none`, `activity`, `audit` (the default) and `full`. Higher levels give you more audit data
but slow the engine down and grow the database. This project's tests use `full`.

**How do you version a process definition?**
Each changed deployment creates a new version. New instances use the latest version;
running instances stay on their original version unless you migrate them.

**What is message correlation?**
`runtimeService.createMessageCorrelation("msg").processInstanceBusinessKey(key).correlate()`
wakes up an instance that is waiting at a message event.

### Camunda 7 vs Camunda 8

| | Camunda 7 (this project) | Camunda 8 |
|---|---|---|
| Engine | Java library, embedded or standalone, relational DB | **Zeebe**: distributed, event-streamed, no relational DB |
| Service tasks | `JavaDelegate` or external tasks | **Job workers** only (similar to external tasks) |
| Transactions | Shares the app's DB transaction | No shared transaction; workers must be idempotent |
| Expressions | JUEL `${...}` | FEEL `=...` |
| Status | Community Edition end-of-life (Oct 2025); Enterprise support continues | Actively developed |

Why this project uses Camunda 7: the embedded engine with Spring Boot is the simplest way to
learn BPMN fundamentals, and many existing enterprise systems still run on it. Moving to
Camunda 8 mainly means replacing delegates with job workers and JUEL with FEEL.

---

## ⚠️ Known Limitations (by design, for learning)

- The credit score is **random**; there is no real credit bureau integration.
- `VerifyApplicantDelegate` always sets `approved = true`.
- The expense process has **no rejection path**: every approval task leads to approval.
- The basic loan process (`/api/loan/start`) is not persisted.
- There is no authentication on the custom REST API, and the Camunda admin defaults to `demo` / `demo`.
- Runs on Spring Boot 2.7 / Camunda 7.19. Both are past their open-source support windows; a
  natural next step is upgrading to Spring Boot 3 / Camunda 7.2x (Jakarta) or migrating to Camunda 8.

---

## 📚 Additional Resources

- [Camunda BPM Documentation](https://docs.camunda.org/manual/7.19/)
- [Spring Boot Integration Guide](https://docs.camunda.org/manual/7.19/reference/deployment/spring-boot-starter/)
- [BPMN 2.0 Specification](https://www.omg.org/spec/BPMN/2.0/)
- [Camunda Modeler](https://camunda.com/download/modeler/) - Visual process designer
- [Camunda Community Forum](https://forum.camunda.io/)
- [camunda-bpm-assert](https://github.com/camunda/camunda-bpm-assert) - Process testing assertions

---

**Last Updated:** December 2026
