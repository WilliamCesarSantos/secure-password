package br.com.will.classes.securepassword.controller

import br.com.will.classes.securepassword.dto.LoginRequest
import br.com.will.classes.securepassword.dto.RegisterRequest
import br.com.will.classes.securepassword.dto.UserResponse
import br.com.will.classes.securepassword.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/users")
class UserController(private val userService: UserService) {

    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<UserResponse> {
        val user = userService.register(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(user)
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<UserResponse> {
        val user = userService.login(request)
        return ResponseEntity.ok(user)
    }
}

