package com.example.fantasy

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class FantasyGameApplication

fun main(args: Array<String>) {
    runApplication<FantasyGameApplication>(*args)
}
