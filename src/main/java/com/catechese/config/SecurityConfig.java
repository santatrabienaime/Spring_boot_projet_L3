package com.catechese.config;

import com.catechese.model.User;
import com.catechese.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private UserService userService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return email -> {
            User user = userService.findByEmail(email);
            if (user == null || !user.isEnabled()) {
                throw new UsernameNotFoundException("Utilisateur non trouvé ou non validé");
            }
            
            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getEmail())
                    .password(user.getPassword())
                    .roles(user.getRole().name())
                    .build();
        };
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
            response.sendRedirect("/admin/dashboard");
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                // SecurityConfig.java - Ajouter cette ligne dans les requêtes autorisées
.requestMatchers("/", "/inscription", "/inscription-etudiant/**", "/confirm", "/login", 
               "/css/**", "/js/**", "/webjars/**", "/health", 
               "/error", "/favicon.ico", "/api/public/**").permitAll()
                .requestMatchers("/admin/parametres/**").hasRole("ADMIN")
                .requestMatchers("/admin/classes/**").hasRole("ADMIN")
                .requestMatchers("/admin/quartiers/**").hasRole("ADMIN")
                .requestMatchers("/admin/fikambananas/**").hasRole("ADMIN")
                .requestMatchers("/admin/utilisateurs/**").hasRole("ADMIN")
                .requestMatchers("/admin/backup/**").hasRole("ADMIN")
                .requestMatchers("/admin/dashboard").hasAnyRole("ADMIN", "CATECHISTE")
                .requestMatchers("/admin/etudiants/**").hasAnyRole("ADMIN", "CATECHISTE")
                .requestMatchers("/admin/etudiants/non-baptises/**").hasAnyRole("ADMIN", "CATECHISTE")
                .requestMatchers("/admin/presence/**").hasAnyRole("ADMIN", "CATECHISTE")
                .requestMatchers("/admin/notes/**").hasAnyRole("ADMIN", "CATECHISTE")
                .requestMatchers("/admin/analytics/**").hasAnyRole("ADMIN", "CATECHISTE")
                .requestMatchers("/admin/communication/**").hasAnyRole("ADMIN", "CATECHISTE")
                .requestMatchers("/admin/aide/**").hasAnyRole("ADMIN", "CATECHISTE")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler(authenticationSuccessHandler())
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .rememberMe(remember -> remember
                .key("catecheseSecretKey2024")
                .tokenValiditySeconds(7 * 24 * 60 * 60)
                .rememberMeParameter("remember-me")
            )
            .sessionManagement(session -> session
                .maximumSessions(1)
                .expiredUrl("/login?expired=true")
            );

        return http.build();
    }
}
