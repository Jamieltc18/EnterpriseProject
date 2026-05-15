package com.mycompany.project.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.Table;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Entity
@Table(name = "hr_employee")
public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 120)
    @Column(name = "last_name", nullable = false, length = 120)
    private String lastName;

    @NotBlank
    @Size(max = 120)
    @Column(name = "first_name", nullable = false, length = 120)
    private String firstName;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 8)
    private Title title;

    @NotBlank
    @Size(max = 32)
    @Column(name = "employee_number", nullable = false, unique = true, length = 32)
    private String employeeNumber;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String department;

    @NotBlank
    @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$", message = "Enter a valid mobile number")
    @Column(name = "mobile_phone", nullable = false, length = 32)
    private String mobilePhone;

    @NotBlank
    @Email
    @Size(max = 160)
    @Column(nullable = false, length = 160)
    private String email;

    @NotBlank
    @Size(max = 20)
    @Column(name = "hkid_number", nullable = false, length = 20)
    private String hkidNumber;

    @ManyToMany(mappedBy = "employees")
    private List<TrainingEnrollment> enrollments = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public Title getTitle() {
        return title;
    }

    public void setTitle(Title title) {
        this.title = title;
    }

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public void setEmployeeNumber(String employeeNumber) {
        this.employeeNumber = employeeNumber;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getMobilePhone() {
        return mobilePhone;
    }

    public void setMobilePhone(String mobilePhone) {
        this.mobilePhone = mobilePhone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getHkidNumber() {
        return hkidNumber;
    }

    public void setHkidNumber(String hkidNumber) {
        this.hkidNumber = hkidNumber;
    }

    public List<TrainingEnrollment> getEnrollments() {
        return enrollments;
    }

    public String getDisplayName() {
        return title + " " + firstName + " " + lastName + " (" + employeeNumber + ")";
    }
}
