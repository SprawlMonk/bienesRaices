package qro.core.bienesRaices.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import qro.core.bienesRaices.security.CustomAccessDeniedHandler;
import qro.core.bienesRaices.security.CustomAuthenticationEntryPoint;
import qro.core.bienesRaices.security.CustomUserDetailsService;
import qro.core.bienesRaices.security.JwtAuthenticationFilter;

@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        log.info("Inicializando configuración de Spring Security con JWT y Cookies");

        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .ignoringRequestMatchers("/login", "/auth/**", "/api/**")
            )
            .authorizeHttpRequests(auth -> auth
                // Recursos estáticos y públicos
                .requestMatchers(
                    "/bootstrap/**",
                    "/iconos/**",
                    "/image/**",
                    "/tema/**",
                    "/css/**",
                    "/js/**",
                    "/favicon.ico"
                ).permitAll()
                // Endpoints de autenticación y errores
                .requestMatchers(
                    "/login",
                    "/auth/**",
                    "/error/**",
                    "/api/saludo"
                ).permitAll()
                // Gestión administrativa
                .requestMatchers("/usuarios/**", "/admin/**").hasRole("ADMIN")
                // Módulos protegidos del negocio (venta, compra, reportes): accesibles para administrador y vendedor
                .requestMatchers(
                    "/compra/**",
                    "/venta/**",
                    "/reportes/**"
                ).hasAnyRole("ADMIN", "VENDEDOR", "USER")
                // Módulo de búsquedas: accesible para comprador, vendedor, administrador y usuario estándar
                .requestMatchers("/busqueda/**").hasAnyRole("ADMIN", "VENDEDOR", "COMPRADOR", "USER")
                // Dashboard y cualquier otra petición requiere autenticación
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            )
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable());

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
