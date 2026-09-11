package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public UserDetailsService dbUserDetailsService(
            ClientRepository clientRepository,
            EmployeeRepository employeeRepository
    ) {
        return username -> employeeRepository.findByEmail(username)
                .<UserDetails>map(e -> User.withUsername(e.getEmail()).password(e.getPassword()).roles("EMPLOYEE").build())
                .or(() -> clientRepository.findByEmail(username)
                        .map(c -> User.withUsername(c.getEmail()).password(c.getPassword()).roles("CUSTOMER").build()))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    @Bean
    public InMemoryUserDetailsManager inMemoryUserDetailsManager(PasswordEncoder passwordEncoder) {
        UserDetails admin = User.withUsername("admin@store.local")
                .password(passwordEncoder.encode("Admin#12345"))
                .roles("ADMIN")
                .build();
        UserDetails employee = User.withUsername("employee@store.local")
                .password(passwordEncoder.encode("Emp#12345"))
                .roles("EMPLOYEE")
                .build();
        return new InMemoryUserDetailsManager(admin, employee);
    }

    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService dbUserDetailsService,
            InMemoryUserDetailsManager inMemoryUserDetailsManager,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider inMemoryProvider = new DaoAuthenticationProvider();
        inMemoryProvider.setUserDetailsService(inMemoryUserDetailsManager);
        inMemoryProvider.setPasswordEncoder(passwordEncoder);

        DaoAuthenticationProvider dbProvider = new DaoAuthenticationProvider();
        dbProvider.setUserDetailsService(dbUserDetailsService);
        dbProvider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(List.of(inMemoryProvider, dbProvider));
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .authorizeHttpRequests(auth -> auth
                        // Public
                        .requestMatchers("/", "/index", "/login", "/logout", "/register")
                        .permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/styles/**")
                        .permitAll()
                        .requestMatchers("/appliances", "/appliances/search", "/appliances/page/**")
                        .permitAll()
                        .requestMatchers("/error/**", "/h2-console/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/clients", "/api/clients/authenticate")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/appliances/**")
                        .permitAll()
                        
                        // Admin/Employee
                        .requestMatchers("/orders/approve/**", "/api/orders/approve/**")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers("/appliances/add", "/appliances/edit/**", "/appliances/delete/**")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers(HttpMethod.POST, "/api/appliances/**", "/api/appliances")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers(HttpMethod.PUT, "/api/appliances/**")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers(HttpMethod.DELETE, "/api/appliances/**")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers("/manufacturers/**", "/api/manufacturers/**")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        
                        // Admin
                        .requestMatchers("/employees/**", "/api/employees/**")
                        .hasRole("ADMIN")
                        
                        // Customer/Authenticated
                        .requestMatchers("/cart/**")
                        .hasAnyRole("CUSTOMER", "ADMIN", "EMPLOYEE")
                        .requestMatchers("/profile/**", "/orders/**")
                        .hasAnyRole("CUSTOMER", "ADMIN", "EMPLOYEE")
                        .requestMatchers(HttpMethod.POST, "/api/orders/**")
                        .hasAnyRole("CUSTOMER", "ADMIN", "EMPLOYEE")
                        .requestMatchers(HttpMethod.GET, "/api/orders/**")
                        .hasAnyRole("CUSTOMER", "ADMIN", "EMPLOYEE")

                        .anyRequest()
                        .authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/error/403")
                        .authenticationEntryPoint((request, response, authException) -> response.sendRedirect("/login"))
                )
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                );

        return http.build();
    }
}