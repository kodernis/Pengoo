package pengoo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import pengoo.Factory;

import java.util.Locale;

@Configuration
public class SecurityConfig {

    //algoritmus na kontrolu hesiel.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //nacitanie pouzivatela z databazy podla e-mailu.
    @Bean
    public UserDetailsService userDetailsService() {
        return email -> {
            var user = Factory.INSTANCE.getUserDao()
                    .getByEmail(email.trim().toLowerCase(Locale.ROOT));

            if (user == null) {
                throw new UsernameNotFoundException("User not found");
            }

            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getEmail())
                    .password(user.getPasswordHash())
                    .roles(user.isAdmin() ? "ADMIN" : "USER")
                    .build();
        };
    }

    //nastavenie zabezpecenia REST servera.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth

                        //jazyky su dostupne aj pred prihlasenim.
                        .requestMatchers(HttpMethod.GET, "/languages/**")
                        .permitAll()

                        .requestMatchers("/auth/login")
                        .authenticated()

                        //citanie ucebneho obsahu.
                        .requestMatchers(HttpMethod.GET,
                                "/topics/**",
                                "/lessons/**",
                                "/materials/**",
                                "/translations/**")
                        .authenticated()

                        //uprava ucebneho obsahu iba pre admina.
                        .requestMatchers(
                                "/topics/**",
                                "/lessons/**",
                                "/materials/**",
                                "/translations/**")
                        .hasRole("ADMIN")
                        //registracia bez prihlasenia.
                        .requestMatchers(HttpMethod.POST, "/auth/register")
                        .permitAll()

                        //zoznam pouzivatelov iba pre admina.
                        .requestMatchers(HttpMethod.GET, "/users/get-all")
                        .hasRole("ADMIN")

                        //citanie vlastneho profilu.
                        .requestMatchers(HttpMethod.GET,
                                "/users/get-by-id/**",
                                "/users/get-by-email")
                        .authenticated()

                        //sprava pouzivatelov iba pre admina.
                        .requestMatchers("/users/**")
                        .hasRole("ADMIN")
                        //pristup k vlastnym pokusom a progresu.
                        .requestMatchers(
                                "/user-lessons/**",
                                "/attempts/**",
                                "/attempt-questions/**",
                                "/attempt-answers/**")
                        .authenticated()

                        //uprava vlastneho profilu.
                        .requestMatchers(HttpMethod.PUT, "/profile/**")
                        .authenticated()

                        .anyRequest().denyAll()
                );

        return http.build();
    }
}