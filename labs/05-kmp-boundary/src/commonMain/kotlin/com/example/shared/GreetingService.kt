package com.example.shared

/**
 * Business-facing API kept in commonMain. Platform APIs stay behind tiny adapters.
 */
class GreetingService {
    fun greet(name: String): String {
        require(name.isNotBlank()) { "name must not be blank" }
        return "Hello, ${name.trim()} from ${platformName()}"
    }
}

expect fun platformName(): String
