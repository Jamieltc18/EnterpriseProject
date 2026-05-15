package com.mycompany.project.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Entity
@Table(name = "hr_training_enrollment")
public class TrainingEnrollment implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @Column(name = "program_name", nullable = false, length = 200)
    private String programName;

    @Size(max = 4000)
    @Column(name = "program_description", length = 4000)
    private String programDescription;

    @NotNull
    @Temporal(TemporalType.DATE)
    @Column(name = "enrollment_date", nullable = false)
    private Date enrollmentDate;

    @NotNull
    @Temporal(TemporalType.DATE)
    @Column(name = "training_start_date", nullable = false)
    private Date trainingStartDate;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @Column(name = "total_fee", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalFee;

    @Column(name = "fully_paid", nullable = false)
    private boolean fullyPaid;

    @Column(name = "payment_overdue", nullable = false)
    private boolean paymentOverdue;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "hr_enrollment_employee",
            joinColumns = @JoinColumn(name = "enrollment_id"),
            inverseJoinColumns = @JoinColumn(name = "employee_id"))
    private List<Employee> employees = new ArrayList<>();

    @OneToMany(mappedBy = "enrollment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("paymentDate ASC, id ASC")
    private List<FeePayment> feePayments = new ArrayList<>();

    @OneToMany(mappedBy = "trainingEnrollment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<PaymentWarning> paymentWarnings = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public String getProgramName() {
        return programName;
    }

    public void setProgramName(String programName) {
        this.programName = programName;
    }

    public String getProgramDescription() {
        return programDescription;
    }

    public void setProgramDescription(String programDescription) {
        this.programDescription = programDescription;
    }

    public Date getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(Date enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public Date getTrainingStartDate() {
        return trainingStartDate;
    }

    public void setTrainingStartDate(Date trainingStartDate) {
        this.trainingStartDate = trainingStartDate;
    }

    public BigDecimal getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public boolean isFullyPaid() {
        return fullyPaid;
    }

    public void setFullyPaid(boolean fullyPaid) {
        this.fullyPaid = fullyPaid;
    }

    public boolean isPaymentOverdue() {
        return paymentOverdue;
    }

    public void setPaymentOverdue(boolean paymentOverdue) {
        this.paymentOverdue = paymentOverdue;
    }

    public List<Employee> getEmployees() {
        return employees;
    }

    public void setEmployees(List<Employee> employees) {
        this.employees = employees;
    }

    public List<FeePayment> getFeePayments() {
        return feePayments;
    }

    public List<PaymentWarning> getPaymentWarnings() {
        return paymentWarnings;
    }
}
