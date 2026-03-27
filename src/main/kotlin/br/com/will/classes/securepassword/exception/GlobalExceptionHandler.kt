package br.com.will.classes.securepassword.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.net.URI

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(UserAlreadyExistsException::class)
    fun handleUserAlreadyExists(ex: UserAlreadyExistsException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.message ?: "Conflict").also {
            it.type = URI.create("urn:problem:user-already-exists")
            it.title = "User already registered"
        }

    @ExceptionHandler(InvalidCredentialsException::class)
    fun handleInvalidCredentials(ex: InvalidCredentialsException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.message ?: "Unauthorized").also {
            it.type = URI.create("urn:problem:invalid-credentials")
            it.title = "Invalid credentials"
        }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ProblemDetail {
        val errors = ex.bindingResult.allErrors.associate { error ->
            val field = (error as? FieldError)?.field ?: "field"
            field to (error.defaultMessage ?: "invalid")
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid request data").also {
            it.type = URI.create("urn:problem:validation-error")
            it.title = "Validation error"
            it.setProperty("errors", errors)
        }
    }
}

