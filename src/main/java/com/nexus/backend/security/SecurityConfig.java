package com.nexus.backend.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuración de seguridad: API sin estado (STATELESS) protegida con JWT.
 * <ul>
 *   <li>Públicos: registro, login, refresh, lectura del catálogo, Swagger y health.</li>
 *   <li>ADMIN: crear/editar/borrar juegos, gestionar usuarios, ver todos los pedidos y licencias.</li>
 *   <li>Autenticado (ADMIN o CLIENTE): comprar y ver sus propios pedidos y licencias.</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;
    private final UserDetailsServiceImpl userDetailsService;
    private final int bcryptStrength;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          RestAuthenticationEntryPoint authenticationEntryPoint,
                          RestAccessDeniedHandler accessDeniedHandler,
                          UserDetailsServiceImpl userDetailsService,
                          @Value("${nexus.security.bcrypt-strength:12}") int bcryptStrength) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
        this.userDetailsService = userDetailsService;
        this.bcryptStrength = bcryptStrength;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // API stateless con token en cabecera (no cookies): CSRF no aplica.
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> {})
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/contactos").permitAll()
                        .requestMatchers(
                                "/api/auth/registro", "/api/auth/login", "/api/auth/refresh", "/api/auth/logout",
                                "/api/v1/auth/registro", "/api/v1/auth/login", "/api/v1/auth/refresh", "/api/v1/auth/logout"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/juegos", "/api/juegos/**", "/api/v1/juegos", "/api/v1/juegos/**",
                                "/api/resenas/resumen", "/api/v1/resenas/resumen"
                        ).permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        // Las reseñas propias son editables por CLIENTE/ADMIN, no por VENDEDOR.
                        // Deben declararse antes del PUT/DELETE administrativo de /juegos/**.
                        .requestMatchers(HttpMethod.PUT, "/api/juegos/*/resenas/mia", "/api/v1/juegos/*/resenas/mia")
                            .hasAnyRole("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/juegos/*/resenas/mia", "/api/v1/juegos/*/resenas/mia")
                            .hasAnyRole("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/juegos", "/api/v1/juegos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/juegos/**", "/api/v1/juegos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/juegos/**", "/api/v1/juegos/**").hasRole("ADMIN")
                        .requestMatchers(
                                "/api/usuarios", "/api/usuarios/**",
                                "/api/v1/usuarios", "/api/v1/usuarios/**"
                        ).hasRole("ADMIN")
                        // Logout revoca únicamente el refresh token exacto recibido en el cuerpo.
                        // Es accesible incluso si el access token ya expiró.
                        // Solo CLIENTE y ADMIN pueden comprar o ver sus propios pedidos y licencias.
                        .requestMatchers(HttpMethod.POST, "/api/pedidos", "/api/v1/pedidos").hasAnyRole("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/pedidos/**", "/api/v1/pedidos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,
                                "/api/pedidos/mis-pedidos", "/api/v1/pedidos/mis-pedidos"
                        ).hasAnyRole("CLIENTE", "ADMIN")
                        // VENDEDOR puede consultar el listado de pedidos y sus detalles, no modificarlos.
                        .requestMatchers(HttpMethod.GET,
                                "/api/pedidos", "/api/pedidos/**", "/api/v1/pedidos", "/api/v1/pedidos/**"
                        ).hasAnyRole("ADMIN", "VENDEDOR", "CLIENTE")
                        .requestMatchers(HttpMethod.GET,
                                "/api/licencias/mis-licencias", "/api/v1/licencias/mis-licencias"
                        ).hasAnyRole("CLIENTE", "ADMIN")
                        .requestMatchers("/api/licencias", "/api/v1/licencias").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(bcryptStrength);
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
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
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${nexus.cors.allowed-origins}") String origenes) {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOrigins(Arrays.stream(origenes.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList());
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        cfg.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }
}
