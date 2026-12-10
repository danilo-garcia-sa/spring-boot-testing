package io.kotest.provided

import io.kotest.core.config.AbstractProjectConfig
import io.kotest.extensions.spring.SpringExtension

// Kotest 6.x solo detecta esta clase si el package es exactamente io.kotest.provided
class ProjectConfig : AbstractProjectConfig() {
    override val extensions = listOf(SpringExtension())
}
