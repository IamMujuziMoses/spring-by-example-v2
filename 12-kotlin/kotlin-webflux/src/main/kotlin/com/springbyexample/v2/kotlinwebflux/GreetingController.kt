package com.springbyexample.v2.kotlinwebflux

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * Handles greeting requests.
 *
 * @property greetingService service responsible for greeting operations
 * @author Mujuzi Moses
 */
@RestController
@RequestMapping("/api/kotlin/webflux")
class GreetingController(private val greetingService: GreetingService) {

    @GetMapping("/greeting")
    suspend fun greeting(@RequestParam(required = false) name: String?): String {
        val resolvedName = name ?: "World"
        return greetingService.greet(resolvedName)
    }

    @GetMapping("/greetings")
    suspend fun greetings(): List<String> = greetingService.getGreetings().toList()

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(exception: IllegalArgumentException): ResponseEntity<String> {

        return ResponseEntity.badRequest().body(exception.message ?: "Invalid request.")
    }
}

