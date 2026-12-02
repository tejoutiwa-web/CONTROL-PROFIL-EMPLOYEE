package com.rh.employee_profil_control;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
public class EmployeeProfilControlApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeProfilControlApplication.class, args);
    }
}