package sk.techlingo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordEncoderConfig {

    @Bean
    @SuppressWarnings("deprecation")
    public PasswordEncoder passwordEncoder() {
        // Plain text passwords - no encryption needed for simple dictionary app
        return org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance();
    }
}
