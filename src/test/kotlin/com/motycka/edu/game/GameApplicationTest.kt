package com.motycka.edu.game

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class GameApplicationTest : FunSpec() {

    init {
        test("contextLoads") {
            // This test will simply start the application context to verify if the context loads successfully.
            true shouldBe true
        }
    }
}
