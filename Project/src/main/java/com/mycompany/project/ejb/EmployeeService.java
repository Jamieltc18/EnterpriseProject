package com.mycompany.project.ejb;

import com.mycompany.project.entity.Employee;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Stateless
public class EmployeeService {

    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager entityManager;

    public List<Employee> findAllOrdered() {
        return entityManager.createQuery(
                "SELECT e FROM Employee e ORDER BY e.lastName, e.firstName", Employee.class)
                .getResultList();
    }

    public Employee find(Long id) {
        return entityManager.find(Employee.class, id);
    }

    public void save(Employee employee) {
        if (employee.getId() == null) {
            entityManager.persist(employee);
        } else {
            entityManager.merge(employee);
        }
    }

    public void remove(Long id) {
        Employee ref = entityManager.find(Employee.class, id);
        if (ref != null) {
            entityManager.remove(ref);
        }
    }
}
