package com.mycompany.project.ejb;

import com.mycompany.project.entity.Employee;
import com.mycompany.project.entity.FeePayment;
import com.mycompany.project.entity.PaymentWarning;
import com.mycompany.project.entity.TrainingEnrollment;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Stateless
public class TrainingEnrollmentService {

    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager entityManager;

    @EJB
    private PaymentReminderTimerBean paymentReminderTimerBean;

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public TrainingEnrollment createEnrollment(TrainingEnrollment enrollment, List<Long> employeeIds) {
        enrollment.getEmployees().clear();
        attachEmployees(enrollment, employeeIds);
        entityManager.persist(enrollment);
        entityManager.flush();
        paymentReminderTimerBean.scheduleReminder(enrollment.getId(), enrollment.getTrainingStartDate());
        return enrollment;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public TrainingEnrollment updateEnrollment(TrainingEnrollment detached, List<Long> employeeIds) {
        TrainingEnrollment managed = entityManager.find(TrainingEnrollment.class, detached.getId());
        if (managed == null) {
            throw new IllegalArgumentException("Enrollment not found: " + detached.getId());
        }
        Date previousStart = managed.getTrainingStartDate();
        managed.setProgramName(detached.getProgramName());
        managed.setProgramDescription(detached.getProgramDescription());
        managed.setEnrollmentDate(detached.getEnrollmentDate());
        managed.setTrainingStartDate(detached.getTrainingStartDate());
        managed.setTotalFee(detached.getTotalFee());
        managed.getEmployees().clear();
        attachEmployees(managed, employeeIds);
        if (!sameDay(previousStart, managed.getTrainingStartDate())) {
            paymentReminderTimerBean.cancelReminders(managed.getId());
            paymentReminderTimerBean.scheduleReminder(managed.getId(), managed.getTrainingStartDate());
        }
        return managed;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void addFeePayment(Long enrollmentId, BigDecimal amount, Date paymentDate) {
        TrainingEnrollment enrollment = entityManager.find(TrainingEnrollment.class, enrollmentId);
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment not found: " + enrollmentId);
        }
        if (enrollment.isFullyPaid()) {
            throw new IllegalArgumentException("This enrollment is already fully paid. No further instalments are allowed.");
        }
        BigDecimal total = enrollment.getTotalFee();
        if (total == null) {
            throw new IllegalStateException("Total fee is not set on this enrollment.");
        }
        BigDecimal currentSum = sumPaid(enrollmentId);
        BigDecimal remaining = total.subtract(currentSum);
        if (remaining.signum() <= 0) {
            throw new IllegalArgumentException("There is no remaining balance to pay.");
        }
        if (amount.compareTo(remaining) > 0) {
            throw new IllegalArgumentException(
                    "This payment exceeds the remaining balance. Maximum allowed: " + remaining.toPlainString() + ".");
        }
        FeePayment payment = new FeePayment();
        payment.setEnrollment(enrollment);
        payment.setAmount(amount);
        payment.setPaymentDate(paymentDate);
        entityManager.persist(payment);
        entityManager.flush();

        BigDecimal newSum = currentSum.add(amount);
        if (newSum.compareTo(total) >= 0) {
            applyFullyPaidEffects(enrollment, enrollmentId);
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void markFullyPaid(Long enrollmentId) {
        TrainingEnrollment enrollment = entityManager.find(TrainingEnrollment.class, enrollmentId);
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment not found: " + enrollmentId);
        }
        applyFullyPaidEffects(enrollment, enrollmentId);
    }

    /** Remaining company fee not yet covered by recorded instalments (never negative). */
    public BigDecimal getRemainingBalance(Long enrollmentId) {
        TrainingEnrollment enrollment = entityManager.find(TrainingEnrollment.class, enrollmentId);
        if (enrollment == null || enrollment.getTotalFee() == null) {
            return BigDecimal.ZERO;
        }
        if (enrollment.isFullyPaid()) {
            return BigDecimal.ZERO;
        }
        BigDecimal remaining = enrollment.getTotalFee().subtract(sumPaid(enrollmentId));
        return remaining.signum() < 0 ? BigDecimal.ZERO : remaining;
    }

    private void applyFullyPaidEffects(TrainingEnrollment enrollment, Long enrollmentId) {
        enrollment.setFullyPaid(true);
        enrollment.setPaymentOverdue(false);
        paymentReminderTimerBean.cancelReminders(enrollmentId);
        entityManager.createQuery(
                "UPDATE PaymentWarning w SET w.active = false WHERE w.trainingEnrollment.id = :id AND w.active = true")
                .setParameter("id", enrollmentId)
                .executeUpdate();
    }

    /**
     * Loads enrollment and initializes collections. Avoids multi-collection JOIN FETCH
     * (can produce incorrect / stale rows with EclipseLink).
     */
    public TrainingEnrollment findWithCollections(Long id) {
        TrainingEnrollment enrollment = entityManager.find(TrainingEnrollment.class, id);
        if (enrollment == null) {
            return null;
        }
        enrollment.getEmployees().size();
        enrollment.getFeePayments().size();
        return enrollment;
    }

    public List<TrainingEnrollment> findAllSummaries() {
        return entityManager.createQuery(
                "SELECT e FROM TrainingEnrollment e ORDER BY e.trainingStartDate DESC, e.id DESC",
                TrainingEnrollment.class)
                .getResultList();
    }

    /**
     * Active warnings for enrollments that are not marked fully paid (shown after login).
     */
    public List<PaymentWarning> findActiveWarnings() {
        return entityManager.createQuery(
                "SELECT DISTINCT w FROM PaymentWarning w "
                        + "JOIN FETCH w.trainingEnrollment e "
                        + "WHERE w.active = true AND e.fullyPaid = false",
                PaymentWarning.class)
                .getResultList();
    }

    public BigDecimal sumPaid(Long enrollmentId) {
        Object result = entityManager.createQuery(
                "SELECT COALESCE(SUM(f.amount), 0) FROM FeePayment f WHERE f.enrollment.id = :id")
                .setParameter("id", enrollmentId)
                .getSingleResult();
        if (result instanceof BigDecimal) {
            return (BigDecimal) result;
        }
        if (result instanceof Number) {
            return BigDecimal.valueOf(((Number) result).doubleValue());
        }
        return BigDecimal.ZERO;
    }

    private void attachEmployees(TrainingEnrollment enrollment, List<Long> employeeIds) {
        if (employeeIds == null || employeeIds.isEmpty()) {
            return;
        }
        List<Employee> resolved = new ArrayList<>();
        for (Long employeeId : employeeIds) {
            Employee emp = entityManager.find(Employee.class, employeeId);
            if (emp != null) {
                resolved.add(emp);
            }
        }
        enrollment.getEmployees().addAll(resolved);
    }

    private static boolean sameDay(Date a, Date b) {
        if (a == null || b == null) {
            return false;
        }
        return EnrollmentDateUtils.startOfDay(a).getTime() == EnrollmentDateUtils.startOfDay(b).getTime();
    }
}
