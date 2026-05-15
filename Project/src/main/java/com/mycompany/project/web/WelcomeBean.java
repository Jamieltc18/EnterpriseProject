package com.mycompany.project.web;

import com.mycompany.project.ejb.EnrollmentDateUtils;
import com.mycompany.project.ejb.TrainingEnrollmentService;
import com.mycompany.project.entity.PaymentWarning;
import com.mycompany.project.entity.TrainingEnrollment;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.event.ComponentSystemEvent;

/**
 * Welcome dashboard: loads payment warnings after login, sorted by urgency.
 */
@ManagedBean(name = "welcomeBean")
@ViewScoped
public class WelcomeBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private TrainingEnrollmentService trainingEnrollmentService;

    private List<PaymentWarning> sortedWarnings = new ArrayList<>();

    @PostConstruct
    public void init() {
        refresh();
    }

    public void refreshOnView(ComponentSystemEvent event) {
        refresh();
    }

    public void refresh() {
        List<PaymentWarning> active = trainingEnrollmentService.findActiveWarnings();
        active.sort(Comparator.comparingInt(w ->
                EnrollmentDateUtils.daysUntilCancellationDeadline(w.getTrainingEnrollment().getTrainingStartDate())));
        this.sortedWarnings = active;
    }

    public String formatWarning(PaymentWarning warning) {
        TrainingEnrollment e = warning.getTrainingEnrollment();
        int days = EnrollmentDateUtils.daysUntilCancellationDeadline(e.getTrainingStartDate());
        if (days < 0) {
            return "Payment is overdue for \"" + e.getProgramName() + "\" (past the cancellation deadline).";
        }
        return "Outstanding payment for \"" + e.getProgramName() + "\" — " + days
                + " day(s) remain before automatic cancellation if not settled.";
    }

    public int daysRemaining(PaymentWarning warning) {
        return EnrollmentDateUtils.daysUntilCancellationDeadline(warning.getTrainingEnrollment().getTrainingStartDate());
    }

    public List<PaymentWarning> getSortedWarnings() {
        return sortedWarnings;
    }
}
