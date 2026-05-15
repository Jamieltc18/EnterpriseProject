package com.mycompany.project.web;

import com.mycompany.project.ejb.TrainingEnrollmentService;
import com.mycompany.project.entity.TrainingEnrollment;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

@ManagedBean(name = "enrollmentListBean")
@ViewScoped
public class EnrollmentListBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private TrainingEnrollmentService trainingEnrollmentService;

    private List<TrainingEnrollment> enrollments;

    @PostConstruct
    public void init() {
        refresh();
    }

    public void refresh() {
        enrollments = trainingEnrollmentService.findAllSummaries();
    }

    public List<TrainingEnrollment> getEnrollments() {
        return enrollments;
    }
}
