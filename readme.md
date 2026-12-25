# Camunda Workflow Application

A Spring Boot application that leverages **Camunda BPM** (Business Process Management) to orchestrate and automate complex business workflows. This project demonstrates the implementation of two primary workflow systems: **Expense Approval Process** and **Loan Approval Process**.

## 🎯 Project Overview

This application provides a complete workflow automation solution built on top of the Camunda workflow engine, integrated seamlessly with Spring Boot. It enables organizations to:

- Automate expense approval workflows with role-based decision gateways
- Manage loan applications with credit verification and approval processes
- Track and monitor all workflow executions in real-time
- Execute service tasks and delegate logic through custom Java components

**Key Technologies:**
- **Java 17**
- **Spring Boot 2.7.18**
- **Camunda BPM 7.19.0**
- **Spring Data JPA** (persists business records: loan applications, expense claims)
- **springdoc-openapi / Swagger UI** (interactive, self-documenting API)
- **PostgreSQL** (with H2 support for development)
- **Maven**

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
- **Verify Applicant** (Service Task): Validates applicant information and sets `approved` flag
- **Manager Approval** (User Task): Manager reviews and approves/rejects the loan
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
  - Generates a random credit score between 0-800
  - Sets the `creditScore` process variable
- **Score Gateway**: Conditional routing based on credit score
  - If `creditScore > 600`: Routes to Manual Review
  - If `creditScore ≤ 600`: Auto-declines the application
- **Manual Loan Review** (User Task): Officer reviews and decides on approval
- **Approval Decision Gateway**: Routes based on review decision
- **End Events**: Loan Approved or Loan Declined

**Process Variables:**
- `applicantName` (String): Loan applicant name
- `creditScore` (Integer): Applicant credit score (0-800)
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
git clone <repository-url>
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
curl -X POST http://localhost:8080/api/tasks/<managerTaskId>/complete -d '{}'

# 3. The token moves to Director Approval — complete it to finish
curl http://localhost:8080/api/tasks
curl -X POST http://localhost:8080/api/tasks/<directorTaskId>/complete -d '{}'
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

Camunda automatically creates the following key tables in PostgreSQL:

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
| `server.port` | 8080 | Application server port |
| `camunda.bpm.admin-user.id` | demo | Default admin username |
| `camunda.bpm.admin-user.password` | demo | Default admin password |
| `camunda.bpm.filter.create` | All tasks | Default task filter |
| `camunda.bpm.metrics.enabled` | false | Process metrics tracking |
| `camunda.bpm.database.type` | postgres | Database type |
| `spring.datasource.url` | - | PostgreSQL connection URL |
| `spring.datasource.username` | - | Database user (env var) |
| `spring.datasource.password` | - | Database password (env var) |

### Customizing Application Configuration

**Change server port:**
```yaml
server:
  port: 9090
```

**Enable metrics:**
```yaml
camunda:
  bpm:
    metrics:
      enabled: true
```

**Change admin credentials:**
```yaml
camunda:
  bpm:
    admin-user:
      id: admin
      password: securepassword
```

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
   - Observe `creditScore` variable (0-800 random value)
   - Process routes based on score:
     - **Score > 600**: Routes to "Manual Loan Review" (user task)
       - Open Tasklist and complete the review task
       - Set `approved` variable to true/false
     - **Score ≤ 600**: Routes directly to "Loan Declined" end event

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

## 📚 Additional Resources

- [Camunda BPM Documentation](https://docs.camunda.org/manual/7.19/)
- [Spring Boot Integration Guide](https://docs.camunda.org/manual/7.19/reference/deployment/spring-boot-starter/)
- [BPMN 2.0 Specification](https://www.omg.org/spec/BPMN/2.0/)
- [Camunda Modeler](https://camunda.com/download/modeler/) - Visual process designer

---

## ✉️ Support

For questions or issues related to this application, please refer to:
- Camunda Community Forum: https://forum.camunda.org/
- Spring Boot Documentation: https://spring.io/projects/spring-boot
- Project Issues/Discussions (if using version control)

---

**Last Updated:** March 2026
