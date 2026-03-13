package com.mapit.sup.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.mapit.sup.util.SHAHashingUtil;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return "{bcrypt}" + bcrypt.encode(rawPassword);
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                if (encodedPassword == null) return false;

                String stored = encodedPassword.startsWith("{bcrypt}") 
                    ? encodedPassword.substring("{bcrypt}".length())
                    : encodedPassword;

                if (bcrypt.matches(rawPassword, stored)) return true;

                try {
                    String legacySha = SHAHashingUtil.encryptPassword(rawPassword.toString()).toString();
                    if (bcrypt.matches(legacySha, stored)) return true;
                } catch (Exception ignore) {}

                return false;
            }
        };
    }
}