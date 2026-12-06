package hu.unideb.inf.filmajanlo.configuration;

import hu.unideb.inf.filmajanlo.data.repository.FelhasznaloRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Slf4j
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(FelhasznaloRepository felhasznaloRepository) {
        return azonosito -> felhasznaloRepository.findByFelhasznalonevIgnoreCase(azonosito)
                .or(() -> felhasznaloRepository.findByEmailIgnoreCase(azonosito))
                .map(f -> User.withUsername(f.getFelhasznalonev())
                        .password(f.getJelszo())
                        .roles(f.getFelhasznalonev().equalsIgnoreCase("admin") ? "ADMIN" : "USER")
                        .build())
                .orElseThrow(() -> {
                    log.warn("Sikertelen belepesi kiserlet ismeretlen azonositoval: {}", azonosito);
                    return new UsernameNotFoundException("Nem talalhato felhasznalo: " + azonosito);
                });
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/css/**", "/js/**", "/h2/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/filmek", "/api/rendezok", "/api/rendezok/statisztika").permitAll()
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}