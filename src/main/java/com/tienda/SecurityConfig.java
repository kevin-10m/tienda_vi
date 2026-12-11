package com.tienda;

import com.tienda.domain.Ruta;
import com.tienda.service.RutaService;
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

    /*
     * Las reglas de acceso se leen de la tabla "ruta" al iniciar la aplicación:
     *  - requiere_rol = true  -> la ruta solo la puede usar ese rol
     *  - requiere_rol = false -> la ruta es pública
     * Si se modifica la tabla, hay que reiniciar la aplicación para aplicar los cambios.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, RutaService rutaService) throws Exception {
        var rutas = rutaService.getRutas();
        http.authorizeHttpRequests(request -> {
            //Rutas que siempre deben ser públicas, aunque no estén en la BD
            request.requestMatchers("/login", "/errores/**", "/error",
                    "/fav/**", "/js/**", "/css/**", "/webjars/**").permitAll();
            for (Ruta ruta : rutas) {
                if (ruta.isRequiereRol() && ruta.getRol() != null) {
                    request.requestMatchers(ruta.getRuta()).hasRole(ruta.getRol().getRol());
                } else {
                    request.requestMatchers(ruta.getRuta()).permitAll();
                }
            }
            request.anyRequest().authenticated();
        })
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", false)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll())
                //Página propia cuando el usuario no tiene permisos
                .exceptionHandling(ex -> ex.accessDeniedPage("/errores/403"));
        return http.build();
    }
}
