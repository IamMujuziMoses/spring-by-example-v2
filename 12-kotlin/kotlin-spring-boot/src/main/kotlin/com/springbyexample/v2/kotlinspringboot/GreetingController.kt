package com.springbyexample.v2.kotlinspringboot

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * Exposes greeting endpoints.
 *
 * @author Mujuzi Moses
 */
@RestController
@RequestMapping("/api/kotlin/spring-boot")
class GreetingController(private val greetingService: GreetingService) {

    @GetMapping("/greeting")
    fun greet(@RequestParam(defaultValue = "World") name: String): String {
        return greetingService.greet(name)
    }
}
