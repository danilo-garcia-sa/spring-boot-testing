package springBoot_Testing.service

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class CalculadoraDeDescuentosServiceTest : BehaviorSpec({

    val calculadora = CalculadoraDeDescuentosService()

    Given("la calculadora de descuentos") {

        When("se intenta aplicar un descuento a un monto negativo (-50.0)") {
            Then("debe lanzar la excepción PrecondicionInvalidaException") {
                val excepcion = shouldThrow<PrecondicionInvalidaException> {
                    calculadora.aplicarDescuentosSegunUsuario(userID = "123", monto = -50.0)
                }
                excepcion.message shouldBe "El monto debe ser mayor a cero"
            }
        }

        When("se aplica un descuento a un monto válido (100.0) para el usuario 123") {
            Then("debe devolver el monto con el 25% de descuento") {
                calculadora.aplicarDescuentosSegunUsuario(userID = "123", monto = 100.0) shouldBe 75.0
            }
        }
    }
})
