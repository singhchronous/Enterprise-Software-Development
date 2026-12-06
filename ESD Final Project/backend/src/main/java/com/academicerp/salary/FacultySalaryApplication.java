package com.academicerp.salary;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FacultySalaryApplication {

    public static void main(String[] args) {
        // Salary months and payment dates are Indian calendar dates.
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        SpringApplication.run(FacultySalaryApplication.class, args);
    }
}
