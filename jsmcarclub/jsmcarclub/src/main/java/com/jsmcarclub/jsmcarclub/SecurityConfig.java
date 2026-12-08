package com.jsmcarclub.jsmcarclub;

import com.jsmcarclub.jsmcarclub.domain.Usuario;
import com.jsmcarclub.jsmcarclub.repository.UsuarioRepository;
import com.jsmcarclub.jsmcarclub.service.CustomUserDetailsService;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(
            CustomUserDetailsService userDetailsService) {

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
                new DaoAuthenticationProvider(
                        userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider authenticationProvider,
            UsuarioRepository usuarioRepository)
            throws Exception {

        http
            .authenticationProvider(authenticationProvider)

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(
                        DispatcherType.ERROR,
                        DispatcherType.FORWARD)
                .permitAll()

                .requestMatchers(
                    "/",
                    "/catalogo",
                    "/comparador",
                    "/vehiculo/**",
                    "/login",
                    "/registro",
                    "/error",
                    "/favicon.ico",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/webjars/**"
                ).permitAll()

                .requestMatchers(
                    "/perfil",
                    "/perfil/**"
                ).authenticated()

                .requestMatchers(
                    "/favoritos",
                    "/favoritos/**"
                ).authenticated()

                .requestMatchers(
                    "/admin/usuarios",
                    "/admin/usuarios/**"
                ).hasRole("ADMINISTRADOR")

                .requestMatchers(
                    "/admin",
                    "/admin/**"
                ).hasAnyRole(
                    "ADMINISTRADOR",
                    "COLABORADOR")

                .anyRequest().denyAll()
            )

            .formLogin(form -> form

                .loginPage("/login")

                .loginProcessingUrl("/login")

                .usernameParameter("correo")

                .passwordParameter("contrasena")

                .successHandler(
                    (request, response, authentication) -> {

                        boolean accesoAdministrativo =
                                authentication.getAuthorities()
                                    .stream()
                                    .anyMatch(autoridad ->
                                        autoridad.getAuthority()
                                            .equals(
                                                "ROLE_ADMINISTRADOR")
                                        ||
                                        autoridad.getAuthority()
                                            .equals(
                                                "ROLE_COLABORADOR")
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

        http.addFilterBefore(

            new OncePerRequestFilter() {

                @Override
                protected void doFilterInternal(
                        HttpServletRequest request,
                        HttpServletResponse response,
                        FilterChain filterChain)
                        throws ServletException, IOException {

                    Authentication authentication =
                            SecurityContextHolder
                                .getContext()
                                .getAuthentication();

                    if (authentication != null
                            && authentication.isAuthenticated()
                            && !(authentication
                                instanceof AnonymousAuthenticationToken)) {

                        Usuario usuario = usuarioRepository
                                .findByCorreo(
                                        authentication.getName())
                                .orElse(null);

                        boolean sesionValida =
                                usuario != null
                                && Boolean.TRUE.equals(
                                        usuario.getActivo())
                                && usuario.getRol() != null
                                && authentication.getAuthorities()
                                    .stream()
                                    .anyMatch(autoridad ->
                                        autoridad.getAuthority()
                                            .equals(
                                                "ROLE_"
                                                + usuario.getRol()
                                                    .getNombre()
                                            )
                                    );

                        if (!sesionValida) {

                            SecurityContextHolder.clearContext();

                            HttpSession session =
                                    request.getSession(false);

                            if (session != null) {

                                session.invalidate();
                            }

                            response.sendRedirect(
                                    request.getContextPath()
                                    + "/login");

                            return;
                        }
                    }

                    filterChain.doFilter(
                            request,
                            response);
                }
            },

            AuthorizationFilter.class
        );

        return http.build();
    }
}