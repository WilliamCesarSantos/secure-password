package br.com.will.classes.securepassword.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder
import org.springframework.stereotype.Service

@Service
class PasswordHashService(
    private val argon2Encoder: Argon2PasswordEncoder,
    @param:Value("\${security.password.pepper}") private val pepper: String
) {

    init {
        require(pepper.isNotBlank()) {
            "The security.password.pepper property must be set via the PASSWORD_PEPPER environment variable"
        }
    }

    fun hash(password: String, email: String): String =
        requireNotNull(argon2Encoder.encode(materialFor(password, email))) {
            "Failed to generate Argon2 hash"
        }

    fun matches(password: String, email: String, storedHash: String): Boolean =
        argon2Encoder.matches(materialFor(password, email), storedHash)

    private fun materialFor(password: String, email: String): String = buildString {
        append(email).append(pepper).append(password)
    }

}
