package com.example.employee_api.controller;
import com.example.employee_api.entity.Employee;
import com.example.employee_api.service.EmployeeService;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController 
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService employeeService;
    //dependency injection using constructor
    public EmployeeController(EmployeeService employeeService){
        this.employeeService=employeeService;
    }
    @PostMapping
    public Employee creatEmployee(@RequestBody Employee employee){
        return employeeService.creatEmployee(employee);
    }
    @GetMapping 
    public List<Employee> getEmployees(){
        return employeeService.getEmployees();
    }
    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable Long id){
        return employeeService.getEmployeeById(id);
    }
    @PutMapping("/{id}")
    public Employee updateEmployee(@PathVariable Long id,@RequestBody Employee employee){
        return employeeService.updatEmployee(id, employee);
    }
    @DeleteMapping("/{id}")
    public String deleteEmployee(@PathVariable Long id){
        employeeService.deleteEmployee(id);
        return "Employee Deleted Successfully!";
    }
}
