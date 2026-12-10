package springBoot_Testing.controlador

import com.ninjasquad.springmockk.MockkBean
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import springBoot_Testing.service.CalculadoraDeDescuentosService
import springBoot_Testing.service.PrecondicionInvalidaException

// @WebMvcTest SOLO levanta la capa web (rutas, JSON, HTTP).
@WebMvcTest(CalculadoraDeDescuentosController::class)
class CalculadoraDeDescuentosControllerTest(
    private val navegador: MockMvc,
    // Mock del servicio: el código real de la calculadora NUNCA se ejecuta acá.
    @MockkBean private val calculadora: CalculadoraDeDescuentosService,
) : BehaviorSpec({

    Given("un endpoint para calcular descuentos /api/descuentos") {

        // ---------- Flujo exitoso ----------
        And("un usuario 123 al cual se le aplica un descuento del 25% sin importar el monto") {
            every {
                calculadora.aplicarDescuentosSegunUsuario("123", 100.0)
            } returns 75.0

            When("se hace una consulta GET /api/descuentos?userID=123&monto=100.0") {
                val respuesta = navegador.perform(
                    get("/api/descuentos")
                        .param("userID", "123")
                        .param("monto", "100.0"),
                )

                Then("deberia obtener respuesta con estado ok") {
                    respuesta.andExpect(status().isOk)
                }

                And("un campo para el final de la compra que deberia ser de 75.0") {
                    respuesta.andExpect(jsonPath("$.montoFinal").value(75.0))
                }
            }
        }

        // ---------- Caso borde: excepción de negocio ----------
        And("un usuario 123 quiere aplicar descuentos a un monto menor a 0") {
            every {
                calculadora.aplicarDescuentosSegunUsuario("123", -10.0)
            } throws PrecondicionInvalidaException("El monto debe ser mayor a cero")

            When("se hace la petición con el monto inválido") {
                val respuesta = navegador.perform(
                    get("/api/descuentos")
                        .param("userID", "123")
                        .param("monto", "-10.0")
                )

                Then("el controlador debe traducir la excepción a un estado HTTP 400 Bad Request") {
                    respuesta.andExpect(status().isBadRequest)
                }

                And("debe devolver un formato JSON estructurado con el mensaje de error") {
                    respuesta.andExpect(jsonPath("$.error").value("El monto debe ser mayor a cero"))
                }
            }
        }
    }
})
