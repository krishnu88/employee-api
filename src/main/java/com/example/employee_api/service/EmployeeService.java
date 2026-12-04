package com.example.employee_api.service;
import org.springframework.stereotype.Service;
import java.util.*;
import com.example.employee_api.entity.Employee;
import com.example.employee_api.repository.EmployeeRepository;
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
            return employeeRepository.save(employee);
        }
        //fetches all the Employees stored in database
        public List<Employee> getEmployees(){
            return employeeRepository.findAll();
        }
        //fetch employee by Id
        public Employee getEmployeeById(Long id){
            return employeeRepository.findById(id).orElseThrow(()->new RuntimeException("Employee Not Found!"));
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

// {
//     "email":"admin@gmail.com",
//     "password": "Admin@12345"
// }
// {
//     "statusCode": 200,
//     "status": "SUCCESS",
//     "message": "Login successful",
//     "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbkBnbWFpbC5jb20iLCJ1c2VySWQiOjEsInJvbGUiOiJVU0VSIiwiaWF0IjoxNzk2MzgwMDQ2LCJleHAiOjE3OTYzODAzNDZ9.8oYjm4wUd-L2H7arNDfHbaQ9RUS_a6Cumw-U9TOIrGU",
//     "refreshToken": "phnAXyUjb1RGQ5cn04NBSiXD0bGKwwoNJASJ8-E8tpo",
//     "user": {
//         "id": 1,
//         "email": "admin@gmail.com",
//         "role": "USER"
//     },
//     "expiresIn": 300,
//     "tokenType": "Bearer"
// }

// {
//     "email":"Ram@gmail.com",
//     "password": "Ram@12345"
// }

// {
//     "statusCode": 200,
//     "status": "SUCCESS",
//     "message": "Login successful",
//     "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJSYW1AZ21haWwuY29tIiwidXNlcklkIjoyLCJyb2xlIjoiVVNFUiIsImlhdCI6MTc5NjM4MDA4OSwiZXhwIjoxNzk2MzgwMzg5fQ.POpX0GnjrGVafRhCTJrN7j9b0eQixTcuzxG6N-twOQY",
//     "refreshToken": "SS_RIzokzW7_lFz2GCkC5eexBMeHgy0pTY2S7ZdtgNY",
//     "user": {
//         "id": 2,
//         "email": "Ram@gmail.com",
//         "role": "USER"
//     },
//     "expiresIn": 300,
//     "tokenType": "Bearer"
// }