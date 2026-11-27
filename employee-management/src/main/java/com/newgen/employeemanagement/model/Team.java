package com.newgen.employeemanagement.model;

import java.util.List;

public record Team(Manager manager, List<Employee> employees) {
}
