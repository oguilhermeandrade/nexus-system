package br.edu.ads.nexus.config;
import br.edu.ads.nexus.security.JwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@Configuration @EnableWebSecurity @EnableMethodSecurity
public class SecurityConfig {
    @Autowired private JwtFilter jwtFilter;
    @Autowired private UserDetailsService userDetailsService;
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/swagger-ui.html","/swagger-ui/**","/api-docs/**").permitAll()
                .requestMatchers("/","/index.html","/*.css","/*.js").permitAll()
                .requestMatchers(HttpMethod.GET,"/produtos/**","/clientes/**","/fornecedores/**","/setups/**","/dashboard/**").hasAnyRole("USER","ADMIN")
                .requestMatchers(HttpMethod.POST,"/vendas/**").hasAnyRole("USER","ADMIN")
                .requestMatchers(HttpMethod.GET,"/vendas/**").hasAnyRole("USER","ADMIN")
                .requestMatchers(HttpMethod.POST,"/produtos/**","/fornecedores/**","/clientes/**","/setups/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,"/produtos/**","/fornecedores/**","/clientes/**","/setups/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH,"/fornecedores/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE,"/**").hasRole("ADMIN")
                .requestMatchers("/usuarios/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .authenticationProvider(authProvider())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean public AuthenticationProvider authProvider() {
        DaoAuthenticationProvider p = new DaoAuthenticationProvider();
        p.setUserDetailsService(userDetailsService);
        p.setPasswordEncoder(passwordEncoder());
        return p;
    }
    @Bean public AuthenticationManager authManager(AuthenticationConfiguration c) throws Exception { return c.getAuthenticationManager(); }
}
