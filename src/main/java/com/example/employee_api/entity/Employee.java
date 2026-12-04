package com.example.employee_api.entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
@Entity
@Table(name="employee")
public class Employee{
    @Id //tells that the column to which it is applied is primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    //Long is wrapper class that can contain null value , long can have 0 it cannot have null values
    private Long id;
    private String email;
    private String department;
    private Double salary;
    private String name;
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getDepartment() {
        return department;
    }
    public void setDepartment(String department) {
        this.department = department;
    }
    public Double getSalary() {
        return salary;
    }
    public void setSalary(Double salary) {
        this.salary = salary;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public Employee(String email, String department, Double salary, String name) {
        this.email = email;
        this.department = department;
        this.salary = salary;
        this.name = name;
    }
    public Employee() {
    }
    
}