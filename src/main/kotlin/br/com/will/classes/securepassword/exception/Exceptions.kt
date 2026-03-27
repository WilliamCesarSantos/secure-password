package br.com.will.classes.securepassword.exception

class UserAlreadyExistsException(message: String) : RuntimeException(message)

class InvalidCredentialsException(message: String) : RuntimeException(message)

