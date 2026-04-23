package cm.ndicsonlabs.apg.security;
//
//import cm.ndicsonlabs.apg.ui.LoginView;
//import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//
//@EnableWebSecurity
//@Configuration
//public class SecurityConfig{
//
//    @Bean
//    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        // Configure your static resources with public access
//        http.authorizeHttpRequests(auth -> {
//            auth.requestMatchers(HttpMethod.GET, "/styles.css").permitAll();
//            auth.requestMatchers(HttpMethod.GET, "/images/*.png").permitAll();
//            auth.requestMatchers("/import").hasAnyRole("ADMIN")
//                    .requestMatchers("/settings").hasAnyRole("ADMIN")
//                    .requestMatchers("/upload-file").hasAnyRole("ADMIN")
//                    .requestMatchers("/report").hasAnyRole("ADMIN");
//        });
//
//        // Configure Vaadin's security using VaadinSecurityConfigurer
//        http.with(VaadinSecurityConfigurer.vaadin(), configurer -> {
//            // This is important to register your login view to the
//            // navigation access control mechanism:
//            configurer.loginView(LoginView.class);
//
//            // You can add any possible extra configurations of your own
//            // here (the following is just an example):
//            // configurer.enableCsrfConfiguration(false);
//        });
//
//        return http.build();
//    }
//
//
////    /**
////     * Demo UserDetailsManager which only provides two hardcoded
////     * in memory users and their roles.
////     * NOTE: This shouldn't be used in real world applications.
////     */
////    @Bean
////    public UserDetailsManager userDetailsService() {
////        UserDetails user =
////                User.withUsername("user")
////                        .password("{noop}user")
////                        .roles("USER")
////                        .build();
////        UserDetails admin =
////                User.withUsername("admin")
////                        .password("{noop}admin")
////                        .roles("ADMIN")
////                        .build();
////        return new InMemoryUserDetailsManager(user, admin);
////    }
////
////    @Bean
////    public InMemoryUserDetailsManager userDetailsService(PasswordEncoder passwordEncoder) {
////        // Admin user definition
////        UserDetails admin = User.withUsername("admin@company.com")
////                .password(passwordEncoder.encode("admin123"))
////                .roles("ADMIN")
////                .build();
////
////        // Standard employee definition
////        UserDetails employee = User.withUsername("john.doe@company.com")
////                .password(passwordEncoder.encode("password123"))
////                .roles("EMPLOYEE")
////                .build();
////
////        return new InMemoryUserDetailsManager(admin, employee);
////    }
//
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//}

import cm.ndicsonlabs.apg.ui.LoginView;
import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsService userDetailsService; // provided by UserService
    private final PasswordEncoderConfig passwordEncoderConfig;

    public SecurityConfig(UserDetailsService userDetailsService, PasswordEncoderConfig passwordEncoderConfig) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoderConfig = passwordEncoderConfig;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // === THIS IS THE IMPORTANT PART ===
                .headers(headers -> headers
                                // Option 1: Quickest for local development (recommended while testing)
//                                .frameOptions(frame -> frame.disable())

                                // Option 2: More secure (only allow same origin or specific sites)
                                .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                )
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(HttpMethod.GET, "/styles.css").permitAll();
                    auth.requestMatchers(HttpMethod.GET, "/**/*.css").permitAll();
                    auth.requestMatchers(HttpMethod.GET, "/images/*.png").permitAll();
                    auth.requestMatchers(HttpMethod.GET, "/**/*.pdf").permitAll();
                });

        http.with(VaadinSecurityConfigurer.vaadin(), configurer -> configurer.loginView(LoginView.class));

        http.authenticationProvider(authenticationProvider());
        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoderConfig.passwordEncoder());
        return provider;
    }

}
