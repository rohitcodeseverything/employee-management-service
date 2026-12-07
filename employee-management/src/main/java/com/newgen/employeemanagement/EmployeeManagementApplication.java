package com.newgen.employeemanagement;

import com.newgen.employeemanagement.model.*;
import com.newgen.employeemanagement.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@SpringBootApplication
public class EmployeeManagementApplication {

	public static void main(String[] args) {
        SpringApplication.run(EmployeeManagementApplication.class, args);
	}

    // Wipes all employees and re-creates the samples on every start. On by default;
    // set ems.seed.enabled=false (env EMS_SEED_ENABLED=false) to keep existing data.
    @Bean
    @ConditionalOnProperty(name = "ems.seed.enabled", havingValue = "true", matchIfMissing = true)
    public CommandLineRunner commandLineRunner(EmployeeService employeeService) {
        return args -> {
            deleteAllEmployees(employeeService);
            createEmployees(employeeService);
            System.out.println("Done. The database holds " + employeeService.findAll().size() + " employees.");
        };
    }

    private void deleteAllEmployees(EmployeeService employeeService) {
        System.out.println("Deleting all employees...");
        employeeService.deleteAll();
    }

    private void createEmployees(EmployeeService employeeService) {
        log.info("Creating the sample employees...");
        Manager asha = new Manager("Asha Rao", Department.ENGINEERING, 90_000.0,
                LocalDate.of(2016, 4, 4), 6);
        Developer rahul = new Developer("Rahul Verma", Department.ENGINEERING, 65_000.0,
                LocalDate.of(2019, 8, 19), "Java");
        Intern priya = new Intern("Priya Singh", Department.ENGINEERING, 15_000.0,
                LocalDate.of(2026, 6, 1), "Asha Rao");
        Developer meera = new Developer("Meera Nair", Department.ENGINEERING, 60_000.0,
                LocalDate.of(2022, 1, 10), "Python");
        asha.setDetail(new EmployeeDetail("asha.rao@newgen.example", "+91 98450 10001"));
        rahul.setDetail(new EmployeeDetail("rahul.verma@newgen.example", "+91 98450 10002"));
        priya.setDetail(new EmployeeDetail("priya.singh@newgen.example", "+91 98450 10003"));
        meera.setDetail(new EmployeeDetail("meera.nair@newgen.example", "+91 98450 10004"));
        asha.add(rahul);
        asha.add(priya);
        asha.add(meera);
        Manager saved = (Manager) employeeService.save(asha);
        List<Employee> employees = new ArrayList<>();
        employees.add(saved);
        employees.addAll(saved.getReports());
        for (Employee employee : employees) {
            log.info("Saved " + employee.designation() + " " + employee.getName()
                    + ". Generated id: " + employee.getId());
        }
    }

}
