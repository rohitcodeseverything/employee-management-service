package com.newgen.employeemanagement.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "employee_detail")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeDetail {

    @Id
    @Column(name =  "id")
    private Integer id;
    @Column(name = "email")
    private String email;
    @Column(name = "phone")
    private String phone;
    @OneToOne
    @MapsId // Copies the Employee's ID into this entity's @Id field
    @JoinColumn(name = "employee")
    @JsonIgnore
    private Employee employee;

    public EmployeeDetail(String email, String phone) {
        this.email = email;
        this.phone = phone;
    }
}
