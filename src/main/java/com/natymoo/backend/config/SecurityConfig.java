package com.natymoo.backend.config;

import com.natymoo.backend.security.CustomUserDetailsService;
import com.natymoo.backend.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_EMPLEADO = "EMPLEADO";

    private static final String API_PRODUCTOS = "/api/productos/**";
    private static final String API_CATEGORIAS = "/api/categorias/**";
    private static final String API_VARIANTES = "/api/variantes-producto/**";
    private static final String API_IMAGENES = "/api/imagenes-producto/**";
    private static final String API_NOVEDADES = "/api/novedades/**";
    private static final String API_HISTORIAL = "/api/historial-estado-orden/**";

    private static final String SWAGGER_UI = "/swagger-ui/**";
    private static final String SWAGGER_HTML = "/swagger-ui.html";
    private static final String API_DOCS = "/v3/api-docs/**";
    private static final String API_DOCS_YAML = "/v3/api-docs.yaml";

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthFilter jwtAuthFilter;

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Value("${app.swagger.enabled:false}")
    private boolean swaggerEnabled;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    @SuppressWarnings("java:S4502")
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(h -> h
                        .frameOptions(f -> f.deny())
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000))
                        .referrerPolicy(r -> r.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER)))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers("/api/auth/**").permitAll();
                    auth.requestMatchers("/api/public/**").permitAll();

                    if (swaggerEnabled) {
                        auth.requestMatchers(SWAGGER_UI, SWAGGER_HTML, API_DOCS, API_DOCS_YAML).permitAll();
                    } else {
                        auth.requestMatchers(SWAGGER_UI, SWAGGER_HTML, API_DOCS, API_DOCS_YAML).denyAll();
                    }

                    auth.requestMatchers(HttpMethod.GET,
                            API_PRODUCTOS,
                            API_CATEGORIAS,
                            API_VARIANTES,
                            API_IMAGENES,
                            "/api/resenas-producto/**").permitAll();

                    auth.requestMatchers("/api/roles/**", "/api/usuarios/**").hasRole(ROLE_ADMIN);
                    auth.requestMatchers(HttpMethod.POST, "/api/cupones/validar").authenticated();
                    auth.requestMatchers("/api/cupones/**").hasRole(ROLE_ADMIN);

                    auth.requestMatchers(HttpMethod.POST, API_PRODUCTOS).hasRole(ROLE_ADMIN);
                    auth.requestMatchers(HttpMethod.DELETE, API_PRODUCTOS).hasRole(ROLE_ADMIN);
                    auth.requestMatchers(HttpMethod.POST, API_CATEGORIAS).hasRole(ROLE_ADMIN);
                    auth.requestMatchers(HttpMethod.PUT, API_CATEGORIAS).hasRole(ROLE_ADMIN);
                    auth.requestMatchers(HttpMethod.DELETE, API_CATEGORIAS).hasRole(ROLE_ADMIN);
                    auth.requestMatchers(HttpMethod.DELETE, API_VARIANTES).hasRole(ROLE_ADMIN);
                    auth.requestMatchers(HttpMethod.DELETE, API_IMAGENES).hasRole(ROLE_ADMIN);
                    auth.requestMatchers(HttpMethod.DELETE, "/api/ordenes-compra/**").hasRole(ROLE_ADMIN);
                    auth.requestMatchers(HttpMethod.DELETE, API_NOVEDADES).hasRole(ROLE_ADMIN);
                    auth.requestMatchers(HttpMethod.DELETE, "/api/pagos/**").hasRole(ROLE_ADMIN);

                    auth.requestMatchers(HttpMethod.PUT, API_PRODUCTOS).hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.requestMatchers(HttpMethod.POST, API_VARIANTES).hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.requestMatchers(HttpMethod.PUT, API_VARIANTES).hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.requestMatchers(HttpMethod.POST, API_IMAGENES).hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.requestMatchers(HttpMethod.PUT, API_IMAGENES).hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.requestMatchers(HttpMethod.PUT, "/api/ordenes-compra/**").hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.requestMatchers(HttpMethod.POST, API_NOVEDADES).hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.requestMatchers(HttpMethod.PUT, API_NOVEDADES).hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.requestMatchers(HttpMethod.PUT, "/api/pagos/**").hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.requestMatchers(HttpMethod.POST, API_HISTORIAL).hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.requestMatchers(HttpMethod.PUT, API_HISTORIAL).hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.requestMatchers(HttpMethod.DELETE, API_HISTORIAL).hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.requestMatchers(HttpMethod.DELETE, "/api/resenas-producto/**").hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);

                    auth.requestMatchers(HttpMethod.PATCH, "/api/**").hasAnyRole(ROLE_ADMIN, ROLE_EMPLEADO);
                    auth.anyRequest().authenticated();
                })
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(o -> !o.isEmpty())
                .toList();

        if (origins.isEmpty() || origins.contains("*")) {
            throw new IllegalStateException("app.cors.allowed-origins debe listar origenes explicitos (sin '*')");
        }

        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(origins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}