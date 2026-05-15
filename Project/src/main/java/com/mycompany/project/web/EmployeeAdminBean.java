package com.mycompany.project.web;

import com.mycompany.project.ejb.EmployeeService;
import com.mycompany.project.entity.Employee;
import com.mycompany.project.entity.Title;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

@ManagedBean(name = "employeeAdminBean")
@ViewScoped
public class EmployeeAdminBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private EmployeeService employeeService;

    private Employee editor = new Employee();
    private List<Employee> employees;

    @PostConstruct
    public void init() {
        reload();
        editor = new Employee();
    }

    public void reload() {
        employees = employeeService.findAllOrdered();
    }

    public Title[] getTitles() {
        return Title.values();
    }

    public void prepareNew() {
        editor = new Employee();
    }

    public void prepareEdit(Employee employee) {
        editor = employeeService.find(employee.getId());
        if (editor == null) {
            editor = new Employee();
        }
    }

    public String save() {
        employeeService.save(editor);
        reload();
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Saved", "Employee record stored."));
        editor = new Employee();
        return null;
    }

    public void delete(Employee employee) {
        employeeService.remove(employee.getId());
        reload();
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Removed", null));
    }

    public Employee getEditor() {
        return editor;
    }

    public void setEditor(Employee editor) {
        this.editor = editor;
    }

    public List<Employee> getEmployees() {
        return employees;
    }
}
