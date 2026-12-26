package com.newgen.employeemanagement.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

@Configuration
public class SecurityConfig {


    @Bean
    public UserDetailsManager userDetailsManager(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }



    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {


        http.authorizeHttpRequests(
                configurer ->
                        configurer
                                .requestMatchers(HttpMethod.GET, "/api/v1/employees/**").hasRole("EMPLOYEE")
                                .requestMatchers(HttpMethod.POST, "/api/v1/employees").hasRole("MANAGER")
                                .requestMatchers(HttpMethod.PUT, "/api/v1/employees").hasRole("MANAGER")
                                .requestMatchers(HttpMethod.PUT, "/api/v1/employees/**").hasRole("MANAGER")
                                .requestMatchers(HttpMethod.GET, "/api/v1/employee/report").hasRole("MANAGER")
                                .requestMatchers(HttpMethod.PATCH, "/api/v1/employees/**").hasRole("MANAGER")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/employees/**").hasRole("ADMIN")
                                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                                .anyRequest().denyAll());

        http.httpBasic(Customizer.withDefaults());

        http.csrf(csrf -> csrf.disable());

        return http.build();
    }




}
