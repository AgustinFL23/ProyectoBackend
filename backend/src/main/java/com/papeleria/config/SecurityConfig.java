package com.papeleria.config;

import com.papeleria.security.BitacoraFilter;
import com.papeleria.security.EmpleadoUserDetailsService;
import com.papeleria.security.JwtAuthenticationFilter;
import com.papeleria.security.RestAccessDeniedHandler;
import com.papeleria.security.RestAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final BitacoraFilter bitacoraFilter;
    private final EmpleadoUserDetailsService empleadoUserDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationProvider authenticationProvider,
                                                   RestAuthenticationEntryPoint authenticationEntryPoint,
                                                   RestAccessDeniedHandler accessDeniedHandler,
                                                   CorsConfigurationSource corsConfigurationSource) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/recuperar-password").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/v3/api-docs", "/error").permitAll()
                        .requestMatchers("/auth/**").authenticated()
                        .requestMatchers("/empleados/**").hasRole("GERENTE")

                        .requestMatchers(HttpMethod.GET, "/productos/**").hasAnyRole("GERENTE", "DEPENDIENTE")
                        .requestMatchers(HttpMethod.POST, "/productos/**").hasRole("GERENTE")
                        .requestMatchers(HttpMethod.PUT, "/productos/**").hasRole("GERENTE")
                        .requestMatchers(HttpMethod.DELETE, "/productos/**").hasRole("GERENTE")

                        .requestMatchers("/ventas/**").hasAnyRole("GERENTE", "DEPENDIENTE")

                        .requestMatchers(HttpMethod.GET, "/cajas/abiertas", "/cajas/*").hasAnyRole("GERENTE", "DEPENDIENTE")
                        .requestMatchers(HttpMethod.PUT, "/cajas/*/cerrar").hasAnyRole("GERENTE", "DEPENDIENTE")

                        .requestMatchers("/proveedores/**", "/compras/**", "/incidencias/**",
                                "/files/**", "/emails/**", "/bitacora/**", "/cajas/**", "/turnos/**").hasRole("GERENTE")

                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(bitacoraFilter, JwtAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(empleadoUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration(
            JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public FilterRegistrationBean<BitacoraFilter> bitacoraFilterRegistration(BitacoraFilter filter) {
        FilterRegistrationBean<BitacoraFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }
}
