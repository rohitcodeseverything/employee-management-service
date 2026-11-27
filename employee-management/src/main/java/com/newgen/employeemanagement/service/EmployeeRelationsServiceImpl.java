package com.newgen.employeemanagement.service;


import com.newgen.employeemanagement.dao.EmployeeRepository;
import com.newgen.employeemanagement.model.Employee;
import com.newgen.employeemanagement.model.EmployeeDetail;
import com.newgen.employeemanagement.model.Manager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeRelationsServiceImpl implements EmployeeRelationsService {

    private final EmployeeRepository employeeRepository;


    @Override
    public EmployeeDetail saveDetail(Employee employee, String email, String phone) {
        EmployeeDetail employeeDetail = employee.getDetail();
        if(employeeDetail==null){
            EmployeeDetail newDetail = new EmployeeDetail(email, phone);
            newDetail.setEmployee(employee); // owning side; @MapsId derives the id from it
            employee.setDetail(newDetail);
        }  else {
            employeeDetail.setPhone(phone);
            employeeDetail.setEmail(email);
        }
        return employeeRepository.save(employee).getDetail();
    }

    @Override
    public List<Employee> findReports(int managerId) {
        return employeeRepository.findEmployeeByManagerId(managerId);
    }

    @Override
    public Manager findManagerWithReports(int managerId) {
        return employeeRepository.findManagerWithReports(managerId);
    }

    @Override
    public void assignManager(Employee employee, Manager manager) {
        employee.setManager(manager);
        employeeRepository.save(employee);
    }


}
