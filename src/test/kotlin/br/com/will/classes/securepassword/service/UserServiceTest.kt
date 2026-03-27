package br.com.will.classes.securepassword.service

import br.com.will.classes.securepassword.dto.LoginRequest
import br.com.will.classes.securepassword.dto.RegisterRequest
import br.com.will.classes.securepassword.entity.User
import br.com.will.classes.securepassword.exception.InvalidCredentialsException
import br.com.will.classes.securepassword.exception.UserAlreadyExistsException
import br.com.will.classes.securepassword.repository.UserRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder
import java.util.UUID

class UserServiceTest {

    private val argon2 = Argon2PasswordEncoder(16, 32, 1, 65536, 3)
    private val passwordHashService = PasswordHashService(argon2, "test-password-pepper")

    @Test
    fun `register should generate argon2 hash and save user`() {
        val repository = mock<UserRepository>()
        whenever(repository.existsByEmail("will@example.com")).thenReturn(false)
        whenever(repository.save(any())).thenAnswer { invocation ->
            invocation.getArgument<User>(0)
        }

        val service = UserService(repository, passwordHashService)
        val captor = argumentCaptor<User>()

        service.register(
            RegisterRequest(
                name = "Will",
                email = "will@example.com",
                password = "super-secure-password"
            )
        )

        org.mockito.kotlin.verify(repository).save(captor.capture())
        val saved = captor.firstValue

        assertNotEquals("super-secure-password", saved.passwordHash)
        assertTrue(passwordHashService.matches("super-secure-password", "will@example.com", saved.passwordHash))
    }

    @Test
    fun `register with duplicate email should fail`() {
        val repository = mock<UserRepository> {
            on { existsByEmail("will@example.com") } doReturn true
        }

        val service = UserService(repository, passwordHashService)

        assertThrows(UserAlreadyExistsException::class.java) {
            service.register(
                RegisterRequest(
                    name = "Will",
                    email = "will@example.com",
                    password = "super-secure-password"
                )
            )
        }
    }

    @Test
    fun `login with correct password should authenticate`() {
        val encoded = passwordHashService.hash("super-secure-password", "will@example.com")
        val repository = mock<UserRepository>()
        whenever(repository.findByEmail("will@example.com")).thenReturn(
            User(
                id = UUID.randomUUID(),
                name = "Will",
                email = "will@example.com",
                passwordHash = encoded
            )
        )

        val service = UserService(repository, passwordHashService)
        val response = service.login(LoginRequest("will@example.com", "super-secure-password"))

        assertEquals("will@example.com", response.email)
        assertEquals("Will", response.name)
    }

    @Test
    fun `login with incorrect password should return error`() {
        val encoded = passwordHashService.hash("correct-password", "will@example.com")
        val repository = mock<UserRepository>()
        whenever(repository.findByEmail("will@example.com")).thenReturn(
            User(
                id = UUID.randomUUID(),
                name = "Will",
                email = "will@example.com",
                passwordHash = encoded
            )
        )

        val service = UserService(repository, passwordHashService)

        assertThrows(InvalidCredentialsException::class.java) {
            service.login(LoginRequest("will@example.com", "wrong-password"))
        }
    }
}
