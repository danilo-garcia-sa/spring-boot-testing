package springBoot_Testing.controlador

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

data class Mensaje(val message: String)

@RestController
class StatusControlador {

    @GetMapping("/status")
    fun status(): Mensaje {
        return Mensaje("ok")
    }
}
