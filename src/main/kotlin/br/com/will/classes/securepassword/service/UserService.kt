package br.com.will.classes.securepassword.service

import br.com.will.classes.securepassword.dto.LoginRequest
import br.com.will.classes.securepassword.dto.RegisterRequest
import br.com.will.classes.securepassword.dto.UserResponse
import br.com.will.classes.securepassword.entity.User
import br.com.will.classes.securepassword.exception.InvalidCredentialsException
import br.com.will.classes.securepassword.exception.UserAlreadyExistsException
import br.com.will.classes.securepassword.repository.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordHashService: PasswordHashService
) {

    private val log = LoggerFactory.getLogger(UserService::class.java)

    @Transactional
    fun register(request: RegisterRequest): UserResponse {
        if (userRepository.existsByEmail(request.email)) {
            throw UserAlreadyExistsException("Email '${request.email}' is already in use")
        }

        val passwordHash = passwordHashService.hash(request.password, request.email)

        log.debug("Argon2 hash generated for '{}': {}...", request.email, passwordHash.take(20))

        val user = User(
            name = request.name,
            email = request.email,
            passwordHash = passwordHash
        )

        return UserResponse.from(userRepository.save(user))
    }

    @Transactional(readOnly = true)
    fun login(request: LoginRequest): UserResponse {
        val user = userRepository.findByEmail(request.email)
            ?: throw InvalidCredentialsException("Invalid credentials")

        val passwordMatches = passwordHashService.matches(request.password, user.email, user.passwordHash)

        if (!passwordMatches) {
            throw InvalidCredentialsException("Invalid credentials")
        }

        return UserResponse.from(user)
    }
}
