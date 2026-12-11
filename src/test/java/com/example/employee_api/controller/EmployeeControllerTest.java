//Goal -> we need to test EmployeeController without starting real Http server or without calling the database.

package com.example.employee_api.controller;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import com.example.employee_api.config.CustomAuthenticationEntryPoint;
import com.example.employee_api.config.JwtAuthenticationFilter;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import com.example.employee_api.entity.Employee;
import com.example.employee_api.service.EmployeeService;
import static org.mockito.Mockito.when;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
//Allows us to simulate an authenticated user with a particular username and role in a test.
import org.springframework.security.test.context.support.WithMockUser;
//MockMvc allows us to simulate HTTP requests such as GET, POST, PUT and DELETE without starting a real web server.
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import jakarta.servlet.ServletException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
//import mvc related components required to test employee controller
//It focuses on the web layer rather than loading all repositories and services.
//Because we're using @WebMvcTest, which starts a Spring application context.
//Spring is responsible for creating the controller and injecting its dependencies.
//@MockitoBean tells Spring:
//"Register a Mockito mock of EmployeeService in the application context and inject it wherever EmployeeService is required."
//This annotation tells spring to start application context for this test
//ApplicationContext is where spring manages your Beans such as EmployeeController,EmployeeSerice etc
@SpringBootTest
//Configure MockMvc so that we can simulate Http Requests.

@AutoConfigureMockMvc
public class EmployeeControllerTest {
    //- Spring application context involved: dependencies need to be available as Spring beans. We use @MockitoBean to register a mock.
    //- No Spring application context: Mockito manages object creation and injection using @Mock and @InjectMocks.
    //
    @Autowired
    //simulated http client
    private MockMvc mockMvc;
    //It lets us test HTTP behaviour without running a real server
    //@MockitoBean creates a Mockito mock and registers it as a Spring bean.
    @MockitoBean
    //1. Mockito creates a fake EmployeeService.
    //2. Spring registers that mock as a bean in its application context.
    private EmployeeService employeeService;
    //we need to check four things:
    //whether we are able to send get request
    //the controller returns response 200
    //whether we get correct employees
    //whether the controller calls the service method
    //create employees
//    @MockitoBean
//    private JwtAuthenticationFilter jwtAuthenticationFilter;
//
//    @MockitoBean
//    private CustomAuthenticationEntryPoint authenticationEntryPoint;
    @Autowired
    private EmployeeController employeeController;

    @Test
    void controllerShouldBeLoaded() {
        assertNotNull(employeeController);
    }
   @Test
    void shouldReturnEmployees() throws Exception{
       Employee employee1 = new Employee();
       employee1.setName("Ram");
       employee1.setEmail("ram@gmail.com");
       employee1.setDepartment("IT");
       employee1.setSalary(50000.0);

       Employee employee2 = new Employee();
       employee2.setName("Shyam");
       employee2.setEmail("shyam@gmail.com");
       employee2.setDepartment("HR");
       employee2.setSalary(60000.0);
       //mock the service
       when(employeeService.getEmployees())
               .thenReturn(List.of(employee1,employee2));
       //Act : Perform Get Request
       mockMvc.perform(get("/api/employees")
                       .with(user("testuser").roles("USER")))
               //Assert Check Http response
               .andDo(print())
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(2))
               .andExpect(jsonPath("$[0].name").value("Ram"))
               .andExpect(jsonPath("$[1].name").value("Shyam"));
    verify(employeeService)
            .getEmployees();
       System.out.println("SERVICE METHOD WAS CALLED");
   }

    @Test
    void shouldReturnEmployeeById() throws Exception{
        //arrange
        Employee employee1 = new Employee();
        employee1.setName("Ram");
        employee1.setEmail("ram@gmail.com");
        employee1.setDepartment("IT");
        employee1.setSalary(50000.0);
        //we are mocking employeeService so we will write as follows
        when(employeeService.getEmployeeById(1L))
                .thenReturn(employee1);
        //Act : Perform get request
        mockMvc
                .perform(get("/api/employees/1")
                        //with(user("testuser").roles("USER")) provides a mock authenticated user with the USER role, so Spring Security allows the request.
                .with(user("testUser").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ram"))
                .andExpect(jsonPath("$.email").value("ram@gmail.com"))
                .andExpect(jsonPath("$.department").value("IT"));
        //VERIFY WHETHER THE METHOD IS ACTUALLY CALLED OR NOT
        verify(employeeService)
                .getEmployeeById(1L);
    }
    @Test
    //However, in our current MockMvc test setup, the exception is propagating out of request processing rather than being converted into a response.
    //ServletProcessing Request processing throws an exception before MockMvc obtains a response
    void shouldThrowExceptionWhenEmployeeNotFound() throws Exception{
        when(employeeService.getEmployeeById(999L))
                .thenThrow(new RuntimeException("Employee Not Found!"));
        assertThrows(ServletException.class, () -> {
            mockMvc.perform(get("/api/employees/999")
                    .with(user("testuser").roles("USER")));
        });

        verify(employeeService)
                .getEmployeeById(999L);

    }
    @Test
    void shouldUpdateEmployeeByIdAndDetails() throws Exception{
        //arrange
        Employee updatedEmployee = new Employee();
        updatedEmployee.setName("Ram Updated");
        updatedEmployee.setEmail("ram@gmail.com");
        updatedEmployee.setDepartment("HR");
        updatedEmployee.setSalary(60000.0);
        when(employeeService.updatEmployee(eq(1L),any(Employee.class)))
                .thenReturn(updatedEmployee);

        mockMvc.perform(put("/api/employees/1")
                        .with(user("testuser").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Ram Updated",
                                "email": "ram@gmail.com",
                                "department": "HR",
                                "salary": 60000.0
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ram Updated"))
                .andExpect(jsonPath("$.department").value("HR"));

        verify(employeeService)
                .updatEmployee(eq(1L),any(Employee.class));


    }
    @Test
    void shouldThrowExceptionWhenUpdatingEmployeeNotFound() throws Exception{
        when(employeeService.updatEmployee(eq(999L),any(Employee.class)))
                .thenThrow(new RuntimeException("Employee Not Found!"));
        //since error is not handled in our application so it will escape before mockMvc can compare it.
        //so we use servlet exception
        assertThrows(ServletException.class, () -> {
            mockMvc.perform(put("/api/employees/999")
                    .with(user("testuser").roles("ADMIN"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                            "name": "Ram Updated",
                            "email": "ram@gmail.com",
                            "department": "HR",
                            "salary": 60000.0
                        }
                        """));
        });

        verify(employeeService).updatEmployee(eq(999L), any(Employee.class));
    }
    //this does not need when() as the method does not return anyhting it is void
    @Test
    void shouldDeleteEmployee() throws Exception {

        mockMvc.perform(delete("/api/employees/1")
                        .with(user("testuser").roles("ADMIN")))
                .andExpect(status().isOk());

        verify(employeeService).deleteEmployee(1L);
    }
    @Test
    void shouldThrowExceptionWhenDeletingEmployeeNotFound() throws Exception {
        //doThrow configures our mock service to throw error when deleting employee 999
        doThrow(new RuntimeException("Employee Not Found!"))
                .when(employeeService).deleteEmployee(999L);

        assertThrows(ServletException.class, () -> {
            mockMvc.perform(delete("/api/employees/999")
                    .with(user("testuser").roles("ADMIN")));
        });

        verify(employeeService).deleteEmployee(999L);
    }
    @Test
    void shouldCreateEmployee() throws Exception {

        // Arrange
        Employee savedEmployee = new Employee();
        savedEmployee.setName("Ram");
        savedEmployee.setEmail("ram@gmail.com");
        savedEmployee.setDepartment("IT");
        savedEmployee.setSalary(50000.0);

        when(employeeService.creatEmployee(any(Employee.class)))
                .thenReturn(savedEmployee);

        // Act
        mockMvc.perform(post("/api/employees")
                        .with(user("testuser").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Ram",
                                "email": "ram@gmail.com",
                                "department": "IT",
                                "salary": 50000.0
                            }
                            """))

                // Assert
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ram"))
                .andExpect(jsonPath("$.email").value("ram@gmail.com"))
                .andExpect(jsonPath("$.department").value("IT"));

        verify(employeeService).creatEmployee(any(Employee.class));
    }
        @Test
    void  shouldThrowExceptionWhenEmployeeCreationFails() throws Exception{
        when(employeeService.creatEmployee(any(Employee.class)))
                .thenThrow(new RuntimeException("Employee not created!"));
        //since our application doesn't handle this error so it will travel through servlet request processing.
            assertThrows(ServletException.class, () -> {
                mockMvc.perform(post("/api/employees")
                        .with(user("testuser").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "name": "Ram",
                            "email": "ram@gmail.com",
                            "department": "IT",
                            "salary": 50000.0
                        }
                        """));
            });
            verify(employeeService).creatEmployee(any(Employee.class));
        }
}
