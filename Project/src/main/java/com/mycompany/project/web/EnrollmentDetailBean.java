package com.mycompany.project.web;

import com.mycompany.project.ejb.EmployeeService;
import com.mycompany.project.ejb.TrainingEnrollmentService;
import com.mycompany.project.entity.Employee;
import com.mycompany.project.entity.TrainingEnrollment;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ComponentSystemEvent;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.model.SelectItem;

@ManagedBean(name = "enrollmentDetailBean")
@ViewScoped
public class EnrollmentDetailBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private TrainingEnrollmentService trainingEnrollmentService;

    @EJB
    private EmployeeService employeeService;

    private TrainingEnrollment enrollment;
    private Long[] selectedEmployeeIds = new Long[0];
    /** Bound to the amount text field to avoid silent {@code f:convertNumber} failures blocking the action. */
    private String paymentAmountText;
    private Date newPaymentDate = new Date();

    public void prepare(ComponentSystemEvent event) {
        FacesContext ctx = FacesContext.getCurrentInstance();
        if (ctx.isPostback()) {
            return;
        }
        String idParam = ctx.getExternalContext().getRequestParameterMap().get("id");
        if (idParam != null && !idParam.isEmpty()) {
            Long id = Long.valueOf(idParam);
            enrollment = trainingEnrollmentService.findWithCollections(id);
            if (enrollment == null) {
                ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Not found", "Enrollment id " + id));
                enrollment = new TrainingEnrollment();
                enrollment.setEnrollmentDate(new Date());
                enrollment.setTotalFee(BigDecimal.ZERO);
                selectedEmployeeIds = new Long[0];
                return;
            }
            selectedEmployeeIds = enrollment.getEmployees().stream()
                    .map(Employee::getId)
                    .toArray(Long[]::new);
        } else {
            enrollment = new TrainingEnrollment();
            enrollment.setEnrollmentDate(new Date());
            enrollment.setTotalFee(new BigDecimal("0.00"));
            selectedEmployeeIds = new Long[0];
        }
    }

    public List<SelectItem> getEmployeeSelectItems() {
        List<SelectItem> items = new ArrayList<>();
        for (Employee e : employeeService.findAllOrdered()) {
            items.add(new SelectItem(e.getId(), e.getDisplayName()));
        }
        return items;
    }

    public String save() {
        if (selectedEmployeeIds == null || selectedEmployeeIds.length == 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Employees required", "Select at least one employee."));
            return null;
        }
        List<Long> ids = Arrays.asList(selectedEmployeeIds);
        if (enrollment.getId() == null) {
            TrainingEnrollment saved = trainingEnrollmentService.createEnrollment(enrollment, ids);
            return "enrollment-detail?faces-redirect=true&id=" + saved.getId();
        }
        trainingEnrollmentService.updateEnrollment(enrollment, ids);
        return "enrollments?faces-redirect=true";
    }

    public void addPayment() {
        FacesContext faces = FacesContext.getCurrentInstance();
        if (enrollment.getId() == null) {
            faces.addMessage("paymentForm:amountInput",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Save enrollment first", null));
            return;
        }
        if (paymentAmountText == null || paymentAmountText.trim().isEmpty()) {
            faces.addMessage("paymentForm:amountInput",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Amount required", "Enter the instalment amount (e.g. 100 or 100.50)."));
            return;
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(paymentAmountText.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            faces.addMessage("paymentForm:amountInput",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Invalid amount", "Use digits only, e.g. 250.00"));
            return;
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            faces.addMessage("paymentForm:amountInput",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Invalid amount", "Amount must be greater than zero."));
            return;
        }
        if (newPaymentDate == null) {
            faces.addMessage("paymentForm:dateInput",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Date required", null));
            return;
        }
        try {
            trainingEnrollmentService.addFeePayment(enrollment.getId(), amount, newPaymentDate);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            faces.addMessage("paymentForm:amountInput",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Cannot add instalment", ex.getMessage()));
            return;
        }
        enrollment = trainingEnrollmentService.findWithCollections(enrollment.getId());
        paymentAmountText = null;
        newPaymentDate = new Date();
        if (enrollment.isFullyPaid()) {
            faces.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Instalment saved",
                            "Recorded payments now match the company total fee. This enrollment is marked fully paid and the overdue flag is cleared."));
        } else {
            faces.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Instalment saved", null));
        }
    }

    public boolean isAddInstalmentDisabled() {
        if (enrollment == null || enrollment.getId() == null) {
            return true;
        }
        if (enrollment.isFullyPaid()) {
            return true;
        }
        return trainingEnrollmentService.getRemainingBalance(enrollment.getId()).signum() <= 0;
    }

    /** Remaining company fee (for display); zero when fully paid or no balance left. */
    public BigDecimal getRemainingBalance() {
        if (enrollment == null || enrollment.getId() == null) {
            return BigDecimal.ZERO;
        }
        return trainingEnrollmentService.getRemainingBalance(enrollment.getId());
    }

    public void markFullyPaid() {
        if (enrollment.getId() == null) {
            return;
        }
        trainingEnrollmentService.markFullyPaid(enrollment.getId());
        enrollment = trainingEnrollmentService.findWithCollections(enrollment.getId());
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Marked fully paid", "Overdue flag cleared and reminders cancelled."));
    }

    public BigDecimal getTotalPaid() {
        if (enrollment == null || enrollment.getId() == null) {
            return BigDecimal.ZERO;
        }
        return trainingEnrollmentService.sumPaid(enrollment.getId());
    }

    public TrainingEnrollment getEnrollment() {
        return enrollment;
    }

    public void setEnrollment(TrainingEnrollment enrollment) {
        this.enrollment = enrollment;
    }

    public Long[] getSelectedEmployeeIds() {
        return selectedEmployeeIds;
    }

    public void setSelectedEmployeeIds(Long[] selectedEmployeeIds) {
        this.selectedEmployeeIds = selectedEmployeeIds;
    }

    public String getPaymentAmountText() {
        return paymentAmountText;
    }

    public void setPaymentAmountText(String paymentAmountText) {
        this.paymentAmountText = paymentAmountText;
    }

    public Date getNewPaymentDate() {
        return newPaymentDate;
    }

    public void setNewPaymentDate(Date newPaymentDate) {
        this.newPaymentDate = newPaymentDate;
    }
}
