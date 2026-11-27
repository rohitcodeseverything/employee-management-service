package com.newgen.employeemanagement.service;

import com.newgen.employeemanagement.dao.EmployeeRepository;
import com.newgen.employeemanagement.model.Employee;
import com.newgen.employeemanagement.model.Manager;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;


    @Override
    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    @Override
    public Employee findById(Integer id) {
        return employeeRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Employee save(Employee employee) {
        return employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        employeeRepository.findById(id).ifPresent(employee -> {
                if(employee instanceof Manager manager) {
                    for(Employee report : manager.getReports()) {
                        report.setManager(null);
                    }
                }
                employeeRepository.delete(employee);
        });

    }

    @Override
    @Transactional
    public void deleteAll() {
        employeeRepository.deleteAll();
    }
}
