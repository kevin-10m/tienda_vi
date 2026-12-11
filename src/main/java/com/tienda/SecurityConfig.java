package com.tienda;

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

    //Las contraseñas en la BD están encriptadas con BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(request -> request
                //Rutas públicas
                .requestMatchers("/", "/index", "/productos/categoria/**", "/login",
                        "/registro/**", "/errores/**",
                        "/fav/**", "/js/**", "/css/**", "/webjars/**").permitAll()
                //Mantenimientos solo para el administrador
                .requestMatchers("/producto/guardar", "/producto/eliminar",
                        "/categoria/guardar", "/categoria/eliminar").hasRole("ADMIN")
                //Listados y consultas para administrador y vendedor
                .requestMatchers("/producto/listado", "/categoria/listado",
                        "/consultas/**").hasAnyRole("ADMIN", "VENDEDOR")
                .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", false)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll());
        return http.build();
    }
}
