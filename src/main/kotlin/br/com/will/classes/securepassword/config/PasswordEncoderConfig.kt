package br.com.will.classes.securepassword.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder

@Configuration
class PasswordEncoderConfig {

    @Bean
    fun argon2PasswordEncoder(): Argon2PasswordEncoder =
        Argon2PasswordEncoder(
            16,
            32,
            1,
            65536,
            3
        )
}
