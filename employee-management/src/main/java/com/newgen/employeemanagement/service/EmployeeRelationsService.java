package com.newgen.employeemanagement.service;

import com.newgen.employeemanagement.model.Employee;
import com.newgen.employeemanagement.model.EmployeeDetail;
import com.newgen.employeemanagement.model.Manager;

import java.util.List;

public interface EmployeeRelationsService {
    EmployeeDetail saveDetail(Employee employee, String email, String phone);

    List<Employee> findReports(int managerId);

    Manager findManagerWithReports(int managerId);

    void assignManager(Employee employee, Manager manager);
}
