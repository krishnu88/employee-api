package com.example.employee_api.service;
import org.springframework.stereotype.Service;
import java.util.*;
import com.example.employee_api.entity.Employee;
import com.example.employee_api.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
public class EmployeeService {
        //this holds the object of our employeeRepository using this object  we can access the methdos provided by employeeRepository
        private final EmployeeRepository employeeRepository;

        //dependency injection using constructor
        public EmployeeService(EmployeeRepository employeeRepository){
        this.employeeRepository=employeeRepository;
        }
        //creates an Employee
        public Employee creatEmployee(Employee employee){
            log.info("Creating a new employee");
            Employee savedEmployee = employeeRepository.save(employee);
            log.info("Employee created successfully with id: {}", savedEmployee.getId());
            return savedEmployee;
        }
        //fetches all the Employees stored in database
        public List<Employee> getEmployees(){
            return employeeRepository.findAll();
        }
        //fetch employee by Id
        public Employee getEmployeeById(Long id) {
            log.info("Searching for employee with id: {}", id);
            return employeeRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("Employee not found with id: {}", id);
                        return new RuntimeException("Employee Not Found!");
                    });
        }
        //update employee using their Id
        public Employee updatEmployee(Long id,Employee employee){
            Employee existingEmployee=employeeRepository.findById(id).orElseThrow(()->new RuntimeException("Employee not found!!"));
            existingEmployee.setName(employee.getName());
            existingEmployee.setEmail(employee.getEmail());
            existingEmployee.setDepartment(employee.getDepartment());
            existingEmployee.setSalary(employee.getSalary());
            return employeeRepository.save(existingEmployee);
        }
        //delete an already existing employee
        public void deleteEmployee(Long id){
            if(!employeeRepository.existsById(id)){
                throw new RuntimeException("Employee not found");
            }
            employeeRepository.deleteById(id);
        }
}
//use info when something important happens successfully!
//WARN — Something unexpected, but the application can continue
//ERROR — Something has failed
//DEBUG — Detailed information useful during development