package config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.web.filter.CharacterEncodingFilter;
import security.LocaleSettingAuthenticationSuccessHandler;
import security.LocaleSettingLogoutSuccessHandler;

@Configuration
@ComponentScan(basePackages = {"repository.service", "security"})
public class SecurityConfiguration {

    private final UserDetailsService userDetailsService;
    private final LocaleSettingAuthenticationSuccessHandler authenticationSuccessHandler;
    private final LocaleSettingLogoutSuccessHandler logoutSuccessHandler;

    public SecurityConfiguration(UserDetailsService userDetailsService,
                                 LocaleSettingAuthenticationSuccessHandler authenticationSuccessHandler,
                                 LocaleSettingLogoutSuccessHandler logoutSuccessHandler) {
        this.userDetailsService = userDetailsService;
        this.authenticationSuccessHandler = authenticationSuccessHandler;
        this.logoutSuccessHandler = logoutSuccessHandler;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        // Character encoding filter
        CharacterEncodingFilter filter = new CharacterEncodingFilter();
        filter.setEncoding(WebMvcConfiguration.DEFAULT_CHAR_ENCODING);
        filter.setForceEncoding(true);
        http.addFilterBefore(filter, CsrfFilter.class);

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/*", "/welcome", "/register/*").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/welcome")
                        .failureUrl("/login?error")
                        .successHandler(authenticationSuccessHandler)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessHandler(logoutSuccessHandler)
                        .invalidateHttpSession(true)
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
