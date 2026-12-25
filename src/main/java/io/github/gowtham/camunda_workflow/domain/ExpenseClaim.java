package io.github.gowtham.camunda_workflow.domain;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;

/**
 * Business record for an expense claim handled by the expense approval process.
 */
@Entity
@Table(name = "expense_claim")
public class ExpenseClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String employeeName;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false, unique = true)
    private String processInstanceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExpenseStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected ExpenseClaim() {
        // Required by JPA.
    }

    public ExpenseClaim(String employeeName, Double amount, String processInstanceId) {
        this.employeeName = employeeName;
        this.amount = amount;
        this.processInstanceId = processInstanceId;
        this.status = ExpenseStatus.SUBMITTED;
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void updateStatus(ExpenseStatus newStatus) {
        this.status = newStatus;
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public Double getAmount() {
        return amount;
    }

    public String getProcessInstanceId() {
        return processInstanceId;
    }

    public ExpenseStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
