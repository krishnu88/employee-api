package com.example.employee_api.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="employee")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Employee{
    @Id //tells that the column to which it is applied is primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    //Long is wrapper class that can contain null value , long can have 0 it cannot have null values
    private Long id;
    private String email;
    private String department;
    private Double salary;
    private String name;
}
//Lombok is a Java library that reduces boilerplate code by automatically generating commonly required methods through annotations.
//The methods are genarted by java during annotation processing.
//@Data annotation is combination of getter,setter,tostring,equalsandhashcode,reqargsconstructor
