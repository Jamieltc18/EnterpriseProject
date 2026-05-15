package com.mycompany.project.ejb;

import com.mycompany.project.entity.PaymentWarning;
import com.mycompany.project.entity.TrainingEnrollment;
import java.util.Date;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * Executes timer-driven side effects in a new transaction so timeouts are isolated from caller state.
 */
@Stateless
public class TrainingReminderProcessor {

    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager entityManager;

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void handleTimer(Long enrollmentId) {
        TrainingEnrollment enrollment = entityManager.find(TrainingEnrollment.class, enrollmentId);
        if (enrollment == null || enrollment.isFullyPaid()) {
            return;
        }
        PaymentWarning warning = new PaymentWarning();
        warning.setTrainingEnrollment(enrollment);
        warning.setActive(true);
        warning.setCreatedAt(new Date());
        entityManager.persist(warning);
        enrollment.setPaymentOverdue(true);
    }
}
