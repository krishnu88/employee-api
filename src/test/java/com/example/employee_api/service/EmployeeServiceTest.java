package com.example.employee_api.service;


import java.util.List;
import java.util.Optional;
import com.example.employee_api.entity.Employee;
import com.example.employee_api.repository.EmployeeRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
//A unit test should focus on the class being tested, not every possible failure in the entire application.
//integrates Junit with mockito so that mockito annotations work in our test class.
//Line coverage tells us whether lines were executed.
//Branch coverage tells us whether different decision outcomes were tested.
@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {
    //creates a fake EmployeeRepository
    @Mock
    private EmployeeRepository employeeRepository;
    //creates an actual EmployeeService and injects the mock repository into its constructor
    @InjectMocks
    private EmployeeService employeeService;

  @Test
    void shouldCreateEmployee(){
      //Arrange : Create an Employee object
      Employee employee=new Employee();
      employee.setName("Ram");
      employee.setDepartment("IT");
      employee.setEmail("ram@gmail.com");
      employee.setSalary(45000.0);
      //Tell mock repository what to return
      //this is done as mock doesn't automatically perform the actual database operation
      //we must define what it should return
      when(employeeRepository.save(employee))
              .thenReturn(employee);
      //Act : call the actual service method
      Employee result=employeeService.creatEmployee(employee);
      //Assert : Check the result
      assertNotNull(result);
      assertEquals("Ram",employee.getName());
      assertEquals("ram@gmail.com",employee.getEmail());
      //Verify : Check whether save was called
      verify(employeeRepository).save(employee);
  }
  @Test
    void shouldReturnEmployeeById(){
      //Arrange
      Employee employee=new Employee();
      employee.setName("Ram");
      employee.setEmail("ram@gmail.com");
      employee.setDepartment("IT");
      employee.setSalary(87000.0);
      //when someone searches for Employee ID 1 ,pretend that employee exists and return it.
      when(employeeRepository.findById(1l))
              .thenReturn(Optional.of(employee));
      //Act
      Employee result=employeeService.getEmployeeById(1L);
      //Assert
      assertNotNull(result);
      assertEquals("Ram",employee.getName());
      assertEquals("ram@gmail.com",employee.getEmail());
      verify(employeeRepository).findById(1L);

  }
  @Test
    void shouldThrowExceptionWhenEmployeeNotFound(){
    //in tests, we generally specify the most specific expected exception.
    //arrange
    when(employeeRepository.findById(1L))
            .thenReturn(Optional.empty());
    //ACT+ASSERT
      //RuntimeException.class tells what type of exception to expect
      //()-> is a lambda function that tells Junit what opertaion to execute while checking for the exception.
      RuntimeException exception=assertThrows(RuntimeException.class,
              ()->employeeService.getEmployeeById(1L));
      assertEquals("Employee Not Found!",exception.getMessage());
      verify(employeeRepository).findById(1L);
  }
@Test
    void shouldUpdateEmployee(){
      //Arrange existing employee
    Employee existingEmployee = new Employee();
    existingEmployee.setName("Ram");
    existingEmployee.setEmail("ram@gmail.com");
    existingEmployee.setDepartment("IT");
    existingEmployee.setSalary(50000.0);
    //Arrange new employee details
    Employee updatedEmployee = new Employee();
    updatedEmployee.setName("Shyam");
    updatedEmployee.setEmail("shyam@gmail.com");
    updatedEmployee.setDepartment("HR");
    updatedEmployee.setSalary(70000.0);

    when(employeeRepository.findById(1L))
            .thenReturn(Optional.of(existingEmployee));
    when(employeeRepository.save(existingEmployee))
            .thenReturn(existingEmployee);
    Employee result=employeeService.updatEmployee(1L,updatedEmployee);
    //Assert
    assertEquals("Shyam", result.getName());
    assertEquals("shyam@gmail.com", result.getEmail());
    assertEquals("HR", result.getDepartment());
    assertEquals(70000.0, result.getSalary());
    verify(employeeRepository)
            .findById(1L);
    verify(employeeRepository)
            .save(existingEmployee);
  }

  @Test
    void shouldThrowExceptionWhenUpdatingNonExistingEmployee(){
      when(employeeRepository.findById(1L))
              .thenReturn(Optional.empty());
      RuntimeException exception=assertThrows(
              RuntimeException.class,
              () -> employeeService.updatEmployee(1L, new Employee())
      );
      assertEquals("Employee not found!!",exception.getMessage());
      verify(employeeRepository)
              .findById(1L);
      //verify checks whether a particular method was called on mock object!
      //never() tells that the method should have been called 0 times
      verify(employeeRepository, never()).save(any(Employee.class));
  }
  @Test
    void shouldReturnAllEmployees(){
      //Arrange
      Employee employee1 = new Employee();
      employee1.setName("Ram");
      employee1.setEmail("ram@gmail.com");

      Employee employee2 = new Employee();
      employee2.setName("Shyam");
      employee2.setEmail("shyam@gmail.com");
      when(employeeRepository.findAll())
              .thenReturn(List.of(employee1,employee2)); //creates list of employee1 and employee2
      //Act
      List<Employee> result = employeeService.getEmployees();
      //Assert
      assertEquals(2, result.size());
      assertEquals("Ram", result.get(0).getName());
      assertEquals("Shyam", result.get(1).getName());
      verify(employeeRepository)
              .findAll();
  }
    @Test
    void shouldDeleteEmployee(){
        when(employeeRepository.existsById(1L))
                .thenReturn(true);
        employeeService.deleteEmployee(1L);
        //assert
        verify(employeeRepository).existsById(1L);
        verify(employeeRepository).deleteById(1L);
    }
    @Test
    void shouldThrowExceptionWhenDeletingNonExistingEmployee(){
      //arrange
        when(employeeRepository.existsById(1L))
                .thenReturn(false);
        //act+assert
        RuntimeException exception=assertThrows(RuntimeException.class,
                ()->employeeService.deleteEmployee(1L));
        assertEquals("Employee not found",exception.getMessage());
        //verify
        verify(employeeRepository).existsById(1L);
        verify(employeeRepository, never()).deleteById(1L);

    }
}

