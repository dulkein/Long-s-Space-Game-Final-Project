package com.motycka.edu.game

import io.kotest.core.config.AbstractProjectConfig
import io.kotest.core.extensions.Extension
import io.kotest.extensions.spring.SpringExtension

/**
 * Global Kotest configuration for the project.
 * This configuration automatically applies SpringExtension to all test classes,
 * eliminating the need to override extensions() in each Spring-based test.
 */
class ProjectConfig : AbstractProjectConfig() {
    override fun extensions(): List<Extension> = listOf(SpringExtension)
}
