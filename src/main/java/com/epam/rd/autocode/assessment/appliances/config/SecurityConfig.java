package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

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
    public InMemoryUserDetailsManager inMemoryUserDetailsManager(
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username}") String adminEmail,
            @Value("${app.admin.password}") String adminPassword,
            @Value("${app.employee.username}") String employeeEmail,
            @Value("${app.employee.password}") String employeePassword,
            @Value("${app.client.username}") String clientEmail,
            @Value("${app.client.password}") String clientPassword) {

        UserDetails admin = User.withUsername(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .roles("ADMIN")
                .build();

        UserDetails employee = User.withUsername(employeeEmail)
                .password(passwordEncoder.encode(employeePassword))
                .roles("EMPLOYEE")
                .build();

        UserDetails client = User.withUsername(clientEmail)
                .password(passwordEncoder.encode(clientPassword))
                .roles("CUSTOMER")
                .build();

        return new InMemoryUserDetailsManager(admin, employee, client);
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
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (HttpServletRequest request, HttpServletResponse response, Authentication authentication) -> {
            request.getSession(true);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            response.sendRedirect(request.getContextPath() + "/appliances");
        };
    }

    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return (request, response, exception) -> response.sendRedirect(request.getContextPath() + "/login?error");
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/h2-console/**"))
                .authorizeHttpRequests(auth -> auth
                        // Public
                        .requestMatchers("/", "/index", "/login", "/logout", "/register", "/lang")
                        .permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/styles/**")
                        .permitAll()
                        .requestMatchers("/appliances", "/appliances/search", "/appliances/page/**", "/appliances/{id}")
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
                        .requestMatchers("/checkout/**")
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
                        .successHandler(authenticationSuccessHandler())
                        .failureHandler(authenticationFailureHandler())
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