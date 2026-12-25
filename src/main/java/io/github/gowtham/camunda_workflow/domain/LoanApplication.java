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
 * Business record for a loan application handled by the enterprise loan
 * process. It complements Camunda's process state with a queryable,
 * long-lived view of each application and its outcome.
 *
 * <p>Note: Spring Boot 2.7 uses the {@code javax.persistence} API.
 */
@Entity
@Table(name = "loan_application")
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String applicantName;

    /** Links this record back to its Camunda process instance. */
    @Column(nullable = false, unique = true)
    private String processInstanceId;

    /** Null until the credit check runs. */
    private Integer creditScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoanStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected LoanApplication() {
        // Required by JPA.
    }

    public LoanApplication(String applicantName, String processInstanceId) {
        this.applicantName = applicantName;
        this.processInstanceId = processInstanceId;
        this.status = LoanStatus.RECEIVED;
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void updateStatus(LoanStatus newStatus) {
        this.status = newStatus;
        this.updatedAt = Instant.now();
    }

    public void recordCreditScore(int score) {
        this.creditScore = score;
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public String getProcessInstanceId() {
        return processInstanceId;
    }

    public Integer getCreditScore() {
        return creditScore;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
