package br.com.will.classes.securepassword.service

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder

class PasswordHashServiceTest {

    private val argon2 = Argon2PasswordEncoder(16, 32, 1, 65536, 3)

    @Test
    fun `should validate hash with same password, email and pepper`() {
        val service = PasswordHashService(argon2, "test-pepper")

        val hash = service.hash("super-secure-password", "will@example.com")

        assertNotEquals("super-secure-password", hash)
        assertTrue(service.matches("super-secure-password", "will@example.com", hash))
    }

    @Test
    fun `should not validate hash when email is different`() {
        val service = PasswordHashService(argon2, "test-pepper")

        val hash = service.hash("super-secure-password", "will@example.com")

        assertFalse(service.matches("super-secure-password", "other@example.com", hash))
    }

    @Test
    fun `should not validate hash when pepper is different`() {
        val service = PasswordHashService(argon2, "test-pepper")
        val otherService = PasswordHashService(argon2, "another-pepper")

        val hash = service.hash("super-secure-password", "will@example.com")

        assertFalse(otherService.matches("super-secure-password", "will@example.com", hash))
    }
}
