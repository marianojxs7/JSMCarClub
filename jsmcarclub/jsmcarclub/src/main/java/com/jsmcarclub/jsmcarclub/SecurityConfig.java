
package com.jsmcarclub.jsmcarclub;

import com.jsmcarclub.jsmcarclub.service.CustomUserDetailsService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider authenticationProvider)
            throws Exception {

        http
            .authenticationProvider(authenticationProvider)

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/",
                    "/catalogo",
                    "/vehiculo/**",
                    "/login",
                    "/registro",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/webjars/**"
                ).permitAll()

                .requestMatchers("/perfil", "/perfil/**")
                .authenticated()

                .requestMatchers("/favoritos", "/favoritos/**")
                .authenticated()

                .requestMatchers("/admin/**")
                .hasAnyRole("ADMINISTRADOR", "COLABORADOR")

                .anyRequest().permitAll()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("correo")
                .passwordParameter("contrasena")

                .successHandler((request, response, authentication) -> {

                    boolean accesoAdministrativo =
                            authentication.getAuthorities()
                                    .stream()
                                    .anyMatch(autoridad ->
                                        autoridad.getAuthority()
                                            .equals("ROLE_ADMINISTRADOR")
                                        ||
                                        autoridad.getAuthority()
                                            .equals("ROLE_COLABORADOR")
                                    );

                    if (accesoAdministrativo) {

                        response.sendRedirect(
                                request.getContextPath()
                                + "/admin/dashboard");

                    } else {

                        response.sendRedirect(
                                request.getContextPath()
                                + "/catalogo");
                    }
                })

                .failureUrl("/login?error")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}
