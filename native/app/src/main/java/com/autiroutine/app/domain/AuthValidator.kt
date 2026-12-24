package com.autiroutine.app.domain

import com.autiroutine.app.util.Helpers

object AuthValidator {
    fun validateRegistration(fullName: String, email: String, password: String, confirm: String): String? =
        when {
            fullName.trim().length < 2 -> "Please enter your full name."
            !Helpers.isValidEmail(email) -> "Please enter a valid email address."
            Helpers.validatePassword(password) != null -> Helpers.validatePassword(password)
            password != confirm -> "Passwords do not match."
            else -> null
        }

    fun validateLogin(email: String, password: String): String? = when {
        !Helpers.isValidEmail(email) -> "Please enter a valid email address."
        password.isBlank() -> "Please enter your password."
        else -> null
    }
}
