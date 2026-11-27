package com.newgen.employeemanagement.controller;

import com.newgen.employeemanagement.exception.EmployeeBadRequestException;
import com.newgen.employeemanagement.exception.EmployeeNotFoundException;
import com.newgen.employeemanagement.model.Employee;
import com.newgen.employeemanagement.model.EmployeeDetail;
import com.newgen.employeemanagement.service.EmployeeRelationsService;
import com.newgen.employeemanagement.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeRelationsRestController {


    private final EmployeeService employeeService;
    private final EmployeeRelationsService employeeRelationsService;

    @GetMapping("/{employeeId}/detail")
    public ResponseEntity<EmployeeDetail> getDetail(@PathVariable int employeeId) {
        EmployeeDetail detail = findEmployee(employeeId).getDetail();
        if(detail==null){
            throw new EmployeeNotFoundException("Employee Detail not found - " + employeeId);
        }
        return new ResponseEntity(detail, HttpStatus.OK);
    }

    @PutMapping("/{employeeId}/detail")
    public ResponseEntity<EmployeeDetail> putDetail(@PathVariable int employeeId, @RequestBody EmployeeDetail detail) {
        Employee employee = findEmployee(employeeId);
        if (detail.getEmail() == null || detail.getEmail().isBlank()) {
            throw new EmployeeBadRequestException("Employee detail email is required");
        }
        return new ResponseEntity<>(

                employeeRelationsService.saveDetail(employee, detail.getEmail(), detail.getPhone()),
                        HttpStatus.OK
                );
    }

    private Employee findEmployee(int employeeId) {

        Employee employee = employeeService.findById(employeeId);
        if(employee == null) {
            throw new EmployeeNotFoundException("Employee Id not found - " + employeeId);
        }

        return employee;

    }


}
