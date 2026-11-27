package com.newgen.employeemanagement.controller;

import com.newgen.employeemanagement.exception.EmployeeBadRequestException;
import com.newgen.employeemanagement.exception.EmployeeNotFoundException;
import com.newgen.employeemanagement.model.*;
import com.newgen.employeemanagement.service.EmployeeRelationsService;
import com.newgen.employeemanagement.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeRelationsRestController {


    private final EmployeeService employeeService;
    private final EmployeeRelationsService employeeRelationsService;

    public EmployeeRelationsRestController(EmployeeService employeeService, EmployeeRelationsService employeeRelationsService) {
        this.employeeService = employeeService;
        this.employeeRelationsService = employeeRelationsService;
    }

    @GetMapping("/{employeeId}/detail")
    public ResponseEntity<EmployeeDetail> getDetail(@PathVariable int employeeId) {
        EmployeeDetail detail = findEmployee(employeeId).getDetail();
        if(detail==null){
            throw new EmployeeNotFoundException("Employee Detail not found - " + employeeId);
        }
        return new ResponseEntity(detail, HttpStatus.OK);
    }

    @GetMapping("/details")
    public ResponseEntity<List<EmployeeDetail>> getAllDetail() {
        var allEmployeeDetails = employeeService.findAll()
                .stream()
                .map(Employee::getDetail)
                .toList();

        if(allEmployeeDetails==null){
            throw new EmployeeNotFoundException("Employee Detail not found");
        }
        return new ResponseEntity(allEmployeeDetails, HttpStatus.OK);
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

    @GetMapping("/{managerId}/reports")
    public ResponseEntity<List<Employee>> getReports(@PathVariable int managerId) {

        Employee manager = findEmployee(managerId);

        if(! (manager instanceof Manager)) {
            throw new EmployeeBadRequestException("Manager not found" +  managerId);
        }

        List<Employee> employeesUnderManager = employeeRelationsService.findReports(managerId);

        return new ResponseEntity(employeesUnderManager, HttpStatus.OK);
    }

    @GetMapping("/{managerId}/team")
    public Team getTeam(@PathVariable int managerId) {
        Manager manager = (Manager) findEmployee(managerId);
        if(manager == null) {
            findEmployee(managerId);
            throw new EmployeeBadRequestException("Manager not found");
        }
        return new Team(manager, manager.getReports().stream().sorted().toList());
    }

    @GetMapping("/{employeeId}/manager")
    public Reporting getManager(@PathVariable int employeeId) {
        return reporting(findEmployee(employeeId));
    }


    @PutMapping("/{employeeId}/manager")
    public Reporting putManager(@PathVariable int employeeId, @RequestBody Reporting request) {
        Employee employee = findEmployee(employeeId);
        Manager manager = null;

        if (request.managerId() != null) {

            Employee candidate = findEmployee(request.managerId());
            if (candidate == null) {
                throw new EmployeeBadRequestException("Manager id not found" + request.managerId());
            }

            if (!(candidate instanceof Manager)) {
                throw new EmployeeBadRequestException("Employee is not manager " + request.managerId());
            }

            if (candidate.getId() == employeeId) {
                throw new EmployeeBadRequestException("Employee Cannot report to themselves");
            }

            manager = (Manager) candidate;
            for (Manager boss = manager.getManager(); boss != null; boss = boss.getManager()) {

                if (boss.getId() == employeeId) {
                    throw new EmployeeBadRequestException(
                            "Employee " + employeeId + " can't report to employee "
                                    + manager.getId() + ": that would make a loop"
                    );
                }
            }
        }
        employeeRelationsService.assignManager(employee, manager);
        return reporting(employee);
     }


    private Reporting reporting(Employee employee) {
        Manager manager = employee.getManager();
        return new Reporting(employee.getId(), manager == null ? null : manager.getId());

    }


    private Employee findEmployee(int employeeId) {

        Employee employee = employeeService.findById(employeeId);
        if(employee == null) {
            throw new EmployeeNotFoundException("Employee Id not found - " + employeeId);
        }

        return employee;

    }


}
