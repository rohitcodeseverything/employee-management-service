package com.newgen.employeemanagement.dao;

import com.newgen.employeemanagement.model.Department;
import com.newgen.employeemanagement.model.Employee;
import com.newgen.employeemanagement.model.Manager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    List<Employee> findByDepartment(Department department);

    List<Employee> findEmployeeByManagerId(Integer managerId);

    // A derived query name can't express JOIN FETCH, so the JPQL is written out:
    // loads the manager and its lazy reports list in one query.
    @Query("select m from Manager m left join fetch m.reports where m.id = :managerId")
    Manager findManagerWithReports(@Param("managerId") Integer managerId);
}
