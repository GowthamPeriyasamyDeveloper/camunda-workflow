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
- **PostgreSQL** (with H2 support for development)
- **Maven**

---

## 🏗️ Architecture & Components

### Project Structure

```
camunda-workflow/
├── src/main/java/io/github/gowtham/camunda_workflow/
│   ├── CamundaWorkflowApplication.java       # Spring Boot main application
│   ├── controller/
│   │   ├── ExpenseController.java            # Expense workflow REST API
│   │   └── LoanController.java               # Loan workflow REST API
│   ├── delegate/
│   │   ├── VerifyApplicantDelegate.java      # Loan applicant verification
│   │   └── DisburseLoanDelegate.java         # Loan disbursement service
│   └── dto/
│       └── ExpenseRequest.java               # Expense request data model
├── src/main/resources/
│   ├── application.yml                       # Application configuration
│   └── processes/
│       ├── expense-approval-process.bpmn     # Expense workflow definition
│       ├── loan-approval-gateway.bpmn        # Loan workflow with gateway
│       └── loan-approval.bpmn                # Enterprise loan approval flow
├── target/                                   # Compiled output
│   └── camunda-workflow-0.0.1-SNAPSHOT.jar  # Built JAR file
└── pom.xml                 
                             
```

### Core Components

#### 1. **REST Controllers**
- **ExpenseController** (`/expense/*`): Initiates expense approval workflows
- **LoanController** (`/loan/*`): Initiates loan application workflows

#### 2. **Java Delegates**
Custom service task implementations that execute business logic:
- **VerifyApplicantDelegate**: Verifies loan applicant information and sets approval status
- **DisburseLoanDelegate**: Executes loan disbursement logic

#### 3. **Data Transfer Objects (DTOs)**
- **ExpenseRequest**: Encapsulates employee name and expense amount for API requests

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

### 3. **Enterprise Loan Approval Process** (`loan-approval.bpmn`)

**Flow:**
```
Start → Check Credit Score → Score Gateway → (Manual Review OR Auto Decline) → Approval Decision → (Approved OR Declined) → End
```

**Details:**
- **Check Credit Score** (Service Task): Validates applicant credit score
  - *Note: This references `${checkCreditDelegate}` which is not currently implemented*
- **Score Gateway**: Conditional routing based on credit score
  - If `creditScore > 600`: Routes to Manual Review
  - If `creditScore ≤ 600`: Auto-declines the application
- **Manual Loan Review** (User Task): Officer reviews and decides on approval
- **Approval Decision Gateway**: Routes based on review decision
- **End Events**: Loan Approved or Loan Declined

**Process Variables:**
- `creditScore` (Integer): Applicant credit score
- `approved` (Boolean): Final approval decision

**Note:** This is an alternative workflow that provides a more sophisticated loan approval process with automatic credit score validation. It is currently not activated by any REST endpoint. To use it, you would need to implement the `checkCreditDelegate` and create a REST controller endpoint to trigger this process with key `loan-approval-enterprise`.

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

### Step 2: Database Configuration

#### Option A: PostgreSQL (Production/Recommended)

1. **Create database and user:**
   ```sql
   CREATE DATABASE camunda_db;
   CREATE USER camunda_user WITH PASSWORD 'camunda_password';
   GRANT ALL PRIVILEGES ON DATABASE camunda_db TO camunda_user;
   ```

2. **Set environment variables:**
   
   **Windows (PowerShell):**
   ```powershell
   $env:userName = "camunda_user"
   $env:password = "camunda_password"
   ```
   
   **Windows (Command Prompt):**
   ```cmd
   set userName=camunda_user
   set password=camunda_password
   ```
   
   **Linux/macOS (Bash):**
   ```bash
   export userName=camunda_user
   export password=camunda_password
   ```

3. **Update `application.yml` if needed:**
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/camunda_db
       username: ${userName}
       password: ${password}
       driver-class-name: org.postgresql.Driver
   ```

#### Option B: H2 (Development Only)

Uncomment the H2 configuration in `application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:camunda-db
    driverClassName: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true
      path: /h2-console
```

### Step 3: Build the Application

```bash
mvn clean install
```

### Step 4: Run the Application

```bash
mvn spring-boot:run
```

Or run the compiled JAR:
```bash
java -jar target/camunda-workflow-0.0.1-SNAPSHOT.jar
```

The application will start on **http://localhost:8080**

---

## 🔌 API Endpoints

### Expense Workflow

#### **POST /expense/start**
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
curl -X POST http://localhost:8080/expense/start \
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

#### **POST /loan/start**
Starts a new loan approval process.

**Request Parameters:**
| Parameter | Type   | Required | Description        |
|-----------|--------|----------|--------------------|
| name      | String | Yes      | Applicant full name |

**cURL Example:**
```bash
curl -X POST "http://localhost:8080/loan/start?name=Jane+Smith"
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
   curl -X POST http://localhost:8080/expense/start \
     -H "Content-Type: application/json" \
     -d '{"employeeName":"Alice Johnson","amount":7500}'
   ```

2. **Open Camunda Tasklist:** http://localhost:8080/camunda/app/tasklist

3. **Complete "Manager Approval" task**

4. **Complete "Director Approval" task** (routed because amount > 5000)

5. **Verify completion** in Cockpit

---

### Test Loan Approval Workflow

1. **Start process:**
   ```bash
   curl -X POST "http://localhost:8080/loan/start?name=Bob+Brown"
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

## 🔧 Extending the Application

### Adding Custom Delegates

1. Create a new class implementing `JavaDelegate`:

```java
@Component("customDelegate")
public class CustomDelegate implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        // Custom business logic
        execution.setVariable("result", "processed");
    }
}
```

2. Reference in BPMN process:
```xml
<bpmn:serviceTask id="customTask" camunda:delegateExpression="${customDelegate}" />
```

### Adding New Workflows

1. Design BPMN process in Camunda Modeler
2. Save to `src/main/resources/processes/`
3. Create REST endpoint in appropriate controller
4. Start process by key using `RuntimeService`

### Activating the Enterprise Loan Process

To use the Enterprise Loan Approval Process (`loan-approval-enterprise`), follow these steps:

1. **Implement CheckCreditDelegate:**
   ```java
   @Component("checkCreditDelegate")
   public class CheckCreditDelegate implements JavaDelegate {
       @Override
       public void execute(DelegateExecution execution) throws Exception {
           String applicantName = (String) execution.getVariable("name");
           // Add logic to fetch credit score from external system
           int creditScore = 750; // Example score
           execution.setVariable("creditScore", creditScore);
           System.out.println("Credit score for " + applicantName + ": " + creditScore);
       }
   }
   ```

2. **Add endpoint to LoanController:**
   ```java
   @PostMapping("/enterprise-start")
   public String startEnterpriseProcess(@RequestParam String name) {
       runtimeService.startProcessInstanceByKey("loan-approval-enterprise", 
           Map.of("name", name));
       return "Enterprise Loan Process Started";
   }
   ```

3. **Call the new endpoint:**
   ```bash
   curl -X POST "http://localhost:8080/loan/enterprise-start?name=Jane+Doe"
   ```

4. **Monitor in Camunda Cockpit** for the workflow execution

---

## 🐛 Troubleshooting

### Issue: Database Connection Failed

**Error:**
```
org.postgresql.util.PSQLException: Connection to localhost:5432 refused
```

**Solutions:**
- Ensure PostgreSQL is running: `psql --version`
- Verify database exists: `psql -U postgres -c "\l"`
- Check environment variables are set correctly
- Verify connection URL in `application.yml`

---

### Issue: Camunda Tables Not Created

**Error:**
```
Caused by: org.h2.jdbc.JdbcSQLException: Table "ACT_ID_USER" not found
```

**Solutions:**
- Spring Boot should auto-create Camunda tables on first run
- If not created, check database user permissions
- Verify `spring-boot-starter-web` and Camunda starter dependencies are in `pom.xml`

---

### Issue: Admin Login Fails

**Error:**
```
Login failed - Invalid credentials
```

**Solutions:**
- Default credentials are `demo / demo`
- Check `application.yml` for custom credentials
- Clear browser cache and try again

---

### Issue: Process Not Starting

**Error:**
```
Unknown process definition key: 'process-key'
```

**Solutions:**
- Verify BPMN file exists in `src/main/resources/processes/`
- Check `process id` in BPMN matches the key used in REST call
- Rebuild and restart: `mvn clean spring-boot:run`

---

## 📝 Available BPMN Processes

| Process ID | File | Description | Status |
|-----------|------|-------------|--------|
| `expense-approval-process` | expense-approval-process.bpmn | Multi-level expense approval with conditional routing based on amount | Active |
| `loan-process` | loan-approval-gateway.bpmn | Loan approval with verification and disbursement via delegates | Active |
| `loan-approval-enterprise` | loan-approval.bpmn | Advanced loan approval with credit score check and manual review | Defined (Not actively triggered) |

---

## 🚧 Future Enhancements & Missing Implementations

The following features are defined in the BPMN processes but not yet fully implemented:

### Missing Delegates
1. **`checkCreditDelegate`** - Referenced in `loan-approval.bpmn`
   - Should validate credit scores and set `creditScore` variable
   - Implementation location: `src/main/java/io/github/gowtham/camunda_workflow/delegate/CheckCreditDelegate.java`

2. **`processStartListener`** - Referenced in `loan-approval.bpmn`
   - Should execute custom logic when the process starts
   - Implementation location: `src/main/java/io/github/gowtham/camunda_workflow/delegate/ProcessStartListener.java`

### Recommended Next Steps
1. Implement the missing delegates mentioned above
2. Add error handling and validation in existing delegates
3. Create a REST endpoint to trigger the `loan-approval-enterprise` process
4. Add process instance monitoring and logging
5. Implement email notifications upon task completion
6. Add user role-based access control (RBAC) for tasks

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
