package com.newgen.employeemanagement.service;

import com.newgen.employeemanagement.model.Employee;
import com.newgen.employeemanagement.model.EmployeeDetail;

public interface EmployeeRelationsService {
    EmployeeDetail saveDetail(Employee employee, String email, String phone);
}
