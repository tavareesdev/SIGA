package com.exemplo.crud.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                .authorizeHttpRequests(authorize -> authorize
                                                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**")
                                                .permitAll()
                                                .requestMatchers("/h2-console/**").permitAll()

                                                .requestMatchers("/relatorios/**").hasAnyAuthority("ADMIN", "MANAGER")
                                                .requestMatchers("/relatorios/exportar-faturas")
                                                .hasAnyAuthority("ADMIN", "MANAGER")

                                                .requestMatchers("/login", "/logout").permitAll()
                                                .requestMatchers("/usuarios/novo").hasAnyAuthority("ADMIN", "MANAGER")
                                                .requestMatchers("/usuarios/editar/**")
                                                .hasAnyAuthority("ADMIN", "MANAGER")

                                                .requestMatchers("/usuarios/deletar/**").hasAuthority("ADMIN")
                                                .requestMatchers("/perfis/**").hasAuthority("ADMIN")
                                                .requestMatchers("/clientes/**")
                                                .hasAnyAuthority("ADMIN", "MANAGER", "USER")

                                                .requestMatchers("/clientes/novo").hasAnyAuthority("ADMIN", "MANAGER")
                                                .requestMatchers("/clientes/editar/**")
                                                .hasAnyAuthority("ADMIN", "MANAGER")

                                                .requestMatchers("/clientes/deletar/**").hasAuthority("ADMIN")
                                                .requestMatchers("/faturas/**")
                                                .hasAnyAuthority("ADMIN", "MANAGER", "USER")

                                                .requestMatchers("/faturas/nova").hasAnyAuthority("ADMIN", "MANAGER")
                                                .requestMatchers("/faturas/editar/**")
                                                .hasAnyAuthority("ADMIN", "MANAGER")

                                                .requestMatchers("/faturas/deletar/**").hasAuthority("ADMIN")
                                                .requestMatchers("/notas-fiscais/**")
                                                .hasAnyAuthority("ADMIN", "MANAGER", "USER")

                                                .requestMatchers("/notas-fiscais/nova")
                                                .hasAnyAuthority("ADMIN", "MANAGER")

                                                .requestMatchers("/notas-fiscais/editar/**")
                                                .hasAnyAuthority("ADMIN", "MANAGER")

                                                .requestMatchers("/notas-fiscais/cancelar/**")
                                                .hasAnyAuthority("ADMIN", "MANAGER")
                                                
                                                .requestMatchers("/notas-fiscais/deletar/**").hasAuthority("ADMIN")
                                                .anyRequest().authenticated())

                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .loginProcessingUrl("/login")
                                                .defaultSuccessUrl("/", true)
                                                .failureUrl("/login?error=true")
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .logoutSuccessUrl("/login?logout=true")
                                                .invalidateHttpSession(true)
                                                .deleteCookies("JSESSIONID")
                                                .permitAll())
                                .exceptionHandling(exception -> exception
                                                .accessDeniedPage("/acesso-negado"))
                                .csrf(csrf -> csrf.disable())
                                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()));

                return http.build();
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }
}