package com.example.employee_api.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.AfterThrowing;

@Aspect
@Component
@Slf4j
public class LoggingAspect {
    //select all methods inside EmployeeService
    @Pointcut("execution(* com.example.employee_api.service.EmployeeService.*(..))")
    public void employeeServiceMethods(){}
    //tells spring to run the method before a selected method runs
//    @Before("employeeServiceMethods()")
//    public void logBefore(){
//        log.info("EmployeeService method execution started!");
//    }
    //normally spring executes our methods; using @Around annotation gives your advice control over the execution of the method
//ProceedingJoinPoint gives us the mechanism to do that.
    @Around("employeeServiceMethods()")
    public Object logExecutionTime(ProceedingJoinPoint jointPoint) throws Throwable{
        //ProceedingJoinPoint gives us information about the method being intercepted.
        long start=System.currentTimeMillis();
        //joinPoint.proceed() actually executes the original EmployeeService method.
        //we calculate start and end time
        Object result=jointPoint.proceed();
        long end=System.currentTimeMillis();
        log.info("{} executed in {} ms",jointPoint.getSignature().getName(),(end-start));
        return result;
    }
}
