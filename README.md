# SpringBoot - Testing

## Introducción al Testing en Desarrollo Backend con Spring Boot, Kotlin y Kotest

En la construcción de software moderno, el desarrollo backend no se limita únicamente a escribir código funcional que responda a peticiones HTTP o guarde registros en una base de datos. Un sistema robusto requiere de **calidad, predictibilidad y mantenibilidad en el tiempo**. Es en este punto donde el **testing automatizado** se convierte en una disciplina fundamental y no en una tarea opcional.

### La Importancia del Testing Automatizado

Implementar una estrategia sólida de pruebas aporta beneficios críticos al ciclo de vida del desarrollo:

- **Confianza al refactorizar:** Permite modificar, optimizar o estructurar de nuevo la lógica del sistema sin el temor constante a romper funcionalidades que ya estaban operativas (_regresiones_).
- **Documentación viva:** A diferencia de la documentación en texto plano que suele quedar obsoleta, una suite de pruebas describe con precisión técnica exactamente cómo se comporta el sistema bajo distintas condiciones.
- **Reducción de costos de fallo:** Detectar un error durante la fase de desarrollo (ejecutando tests unitarios en cuestión de milisegundos) es infinitamente más rápido y económico que descubrirlo en entornos de producción.

### La Conexión con los Criterios de Aceptación y Casos de Uso

El testing adquiere su mayor valor cuando deja de ser un mero ejercicio técnico y se alinea con el **negocio**. Los proyectos de software exitosos nacen de **casos de uso** bien definidos y **criterios de aceptación** claros expresados por las partes interesadas (_stakeholders_ o analistas de negocio).

Aquí es donde entra en juego la metodología **BDD (_Behavior-Driven Development_)**:

1. **Del Criterio al Test:** Cada regla de negocio se formaliza bajo un lenguaje común basado en la estructura **Dado / Cuando / Entonces** (_Given / When / Then_).
2. **Traducción directa a Código:** Utilizando frameworks expresivos como **Kotest** (en el ecosistema Kotlin), estos criterios expresados en lenguaje natural se traducen en pruebas ejecutables mediante especificaciones como `BehaviorSpec`.
3. **Validación del Contrato:** El test se convierte en la prueba irrefutable de que el caso de uso se ha implementado de acuerdo a los requerimientos especificados, cerrando la brecha entre lo que el negocio solicita y lo que el software realmente ejecuta.

### Niveles de Prueba y Herramientas

Para lograr una cobertura eficiente sin comprometer la velocidad de desarrollo, el testing se estructura en diferentes capas:

- **Tests Unitarios Puros:** Validan la lógica de negocio y los casos de uso en aislamiento total (usando herramientas como **MockK** para simular dependencias externas). Son instantáneos y constituyen la base de la pirámide de pruebas.
- **Tests de Capa Focalizados (_Slice Tests_):** Validan la integración de componentes específicos con el framework Spring Boot (por ejemplo, asegurando que un controlador REST responda con las rutas, códigos HTTP y contratos JSON correctos mediante `@WebMvcTest`).
- **Tests de Integración Global:** Prueban el flujo de extremo a extremo con el contenedor completo de Spring Boot (`@SpringBootTest`), verificando que todas las piezas (controlador, servicio, repositorios) colaboren correctamente.

A través de esta combinación tecnológica —**Spring Boot, Kotlin, Kotest y MockK**— se logra una arquitectura de software testeable, expresiva y alineada con los objetivos reales del proyecto.

## Fuentes

- https://savvily.es/
- https://savvily.es/libros/diseno-agil-con-tdd-java/
- https://medium.com/@farzaadshojaei/effective-testing-in-spring-boot-kotlin-kotest-and-mockito-explained-3f2ed6695def
- https://blog.10pines.com/2024/05/31/una-guia-rapida-para-la-optimizar-tests-con-kotlin-y-spring-boot/
- https://youtu.be/WqygQI2OOn0

---

RESPUESTAS DE LOS DESAFIOS (Modelo de Evaluación: Flujo de Compras y Cupones)

Todo lo de esta sección son **archivos nuevos**. Los tests se corren con `./mvnw test` (en Windows: `.\mvnw.cmd test`).

Estructura de archivos:

```
src/
├── main/kotlin/etec/compras/
│   ├── model/
│   │   └── Cupon.kt
│   ├── exception/
│   │   ├── PrecondicionInvalidaException.kt
│   │   ├── CuponInvalidoException.kt
│   │   └── ManejadorDeErrores.kt
│   ├── repository/
│   │   └── CuponRepository.kt
│   ├── service/
│   │   └── ProcesadorDeComprasService.kt
│   └── controller/
│       └── ComprasController.kt
└── test/kotlin/etec/compras/
    ├── ProcesadorDeComprasUnitTest.kt
    ├── ComprasControllerSliceTest.kt
    └── ProcesamientoDeComprasIntegrationTest.kt
```

---

## Código de producción (lo que se va a testear)

**Archivo: `model/Cupon.kt`**

```kotlin
package etec.compras.model

data class Cupon(
    val codigo: String,
    val porcentajeDescuento: Double,
    val subtotalMinimo: Double = 0.0
)
```

**Archivo: `exception/PrecondicionInvalidaException.kt`**

```kotlin
package etec.compras.exception

class PrecondicionInvalidaException(mensaje: String) : RuntimeException(mensaje)
```

**Archivo: `exception/CuponInvalidoException.kt`**

```kotlin
package etec.compras.exception

class CuponInvalidoException(mensaje: String) : RuntimeException(mensaje)
```

**Archivo: `repository/CuponRepository.kt`**

```kotlin
package etec.compras.repository

import etec.compras.model.Cupon
import org.springframework.stereotype.Repository

interface CuponRepository {
    fun buscarPorCodigo(codigo: String): Cupon?
}

@Repository
class CuponRepositoryEnMemoria : CuponRepository {
    private val cupones = listOf(
        Cupon(codigo = "PRIMERA_COMPRA", porcentajeDescuento = 0.15),
        Cupon(codigo = "BLACK_FRIDAY", porcentajeDescuento = 0.30, subtotalMinimo = 500.0)
    ).associateBy { it.codigo }

    override fun buscarPorCodigo(codigo: String): Cupon? = cupones[codigo]
}
```

**Archivo: `service/ProcesadorDeComprasService.kt`**

```kotlin
package etec.compras.service

import etec.compras.exception.CuponInvalidoException
import etec.compras.exception.PrecondicionInvalidaException
import etec.compras.repository.CuponRepository
import org.springframework.stereotype.Service

@Service
class ProcesadorDeComprasService(
    private val cuponRepository: CuponRepository
) {

    fun calcularMontoFinal(subtotal: Double, codigoCupon: String? = null): Double {
        if (subtotal <= 0.0) {
            throw PrecondicionInvalidaException("El monto total de la compra debe ser mayor a cero")
        }
        if (codigoCupon == null) return subtotal

        val cupon = cuponRepository.buscarPorCodigo(codigoCupon)
            ?: throw CuponInvalidoException("El cupón proporcionado no existe")

        if (subtotal <= cupon.subtotalMinimo) {
            throw CuponInvalidoException(
                "El cupón $codigoCupon solo es válido para subtotales mayores a ${cupon.subtotalMinimo}"
            )
        }
        return subtotal - subtotal * cupon.porcentajeDescuento
    }
}
```

**Archivo: `controller/ComprasController.kt`**

```kotlin
package etec.compras.controller

import etec.compras.service.ProcesadorDeComprasService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/compras")
class ComprasController(
    private val procesadorService: ProcesadorDeComprasService
) {

    @GetMapping("/calcular-descuento")
    fun calcularDescuento(
        @RequestParam subtotal: Double,
        @RequestParam(required = false) cupon: String?
    ): Map<String, Double> {
        return mapOf("montoFinal" to procesadorService.calcularMontoFinal(subtotal, cupon))
    }
}
```

**Archivo: `exception/ManejadorDeErrores.kt`** (traduce las excepciones de negocio a `400 Bad Request` con `{"error": "..."}`)

```kotlin
package etec.compras.exception

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ManejadorDeErrores {

    @ExceptionHandler(CuponInvalidoException::class, PrecondicionInvalidaException::class)
    fun manejarErroresDeNegocio(ex: RuntimeException): ResponseEntity<Map<String, String>> {
        return ResponseEntity.badRequest().body(mapOf("error" to (ex.message ?: "Error de negocio")))
    }
}
```

---

## PARTE 1: Pruebas Unitarias Puras (Criterios A y B)

**Archivo: `ProcesadorDeComprasUnitTest.kt`** (en `src/test/kotlin/etec/compras/`). No levanta Spring: el repositorio se simula con MockK.

```kotlin
package etec.compras

import etec.compras.exception.CuponInvalidoException
import etec.compras.exception.PrecondicionInvalidaException
import etec.compras.model.Cupon
import etec.compras.repository.CuponRepository
import etec.compras.service.ProcesadorDeComprasService
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify

class ProcesadorDeComprasUnitTest : BehaviorSpec({

    val cuponRepository = mockk<CuponRepository>()
    val procesador = ProcesadorDeComprasService(cuponRepository)

    // ---------- Criterio A: Validación de montos mínimos ----------
    Given("un servicio de procesamiento de compras") {

        When("se intenta procesar una orden con un monto total de 0.0") {
            Then("lanza PrecondicionInvalidaException indicando que el monto debe ser mayor a cero") {
                val ex = shouldThrow<PrecondicionInvalidaException> {
                    procesador.calcularMontoFinal(0.0)
                }
                ex.message shouldBe "El monto total de la compra debe ser mayor a cero"
            }
        }

        When("se intenta procesar una orden con un monto total negativo") {
            Then("lanza PrecondicionInvalidaException indicando que el monto debe ser mayor a cero") {
                val ex = shouldThrow<PrecondicionInvalidaException> {
                    procesador.calcularMontoFinal(-50.0)
                }
                ex.message shouldBe "El monto total de la compra debe ser mayor a cero"
            }
        }
    }

    // ---------- Criterio B: Regla del cupón BLACK_FRIDAY ----------
    Given("un carrito con un subtotal de 600.0 y el cupón BLACK_FRIDAY") {

        And("el repositorio conoce el cupón BLACK_FRIDAY (30%, mínimo 500.0)") {
            every {
                cuponRepository.buscarPorCodigo("BLACK_FRIDAY")
            } returns Cupon("BLACK_FRIDAY", 0.30, 500.0)

            When("se calcula el monto final de la compra") {
                val total = procesador.calcularMontoFinal(600.0, "BLACK_FRIDAY")

                Then("se aplica el 30% de descuento y el total es 420.0") {
                    total shouldBe 420.0
                    verify { cuponRepository.buscarPorCodigo("BLACK_FRIDAY") }
                }
            }
        }
    }

    // ---------- Casos borde (extra) ----------
    Given("un subtotal de exactamente 500.0 y el cupón BLACK_FRIDAY") {
        every {
            cuponRepository.buscarPorCodigo("BLACK_FRIDAY")
        } returns Cupon("BLACK_FRIDAY", 0.30, 500.0)

        When("se calcula el monto final") {
            Then("lanza CuponInvalidoException porque el subtotal debe SUPERAR los 500.0") {
                shouldThrow<CuponInvalidoException> {
                    procesador.calcularMontoFinal(500.0, "BLACK_FRIDAY")
                }
            }
        }
    }

    Given("un cupón que no existe en el repositorio") {
        every { cuponRepository.buscarPorCodigo("INVENTADO") } returns null

        When("se calcula el monto final") {
            Then("lanza CuponInvalidoException con el mensaje 'El cupón proporcionado no existe'") {
                val ex = shouldThrow<CuponInvalidoException> {
                    procesador.calcularMontoFinal(100.0, "INVENTADO")
                }
                ex.message shouldBe "El cupón proporcionado no existe"
            }
        }
    }
})
```

---

## PARTE 2: Test de Capa Focalizado, Slice Test (Criterios C y D)

**Archivo: `ComprasControllerSliceTest.kt`** (en `src/test/kotlin/etec/compras/`). Solo se levanta la capa web: el servicio es un `@MockkBean`.

```kotlin
package etec.compras

import com.ninjasquad.springmockk.MockkBean
import etec.compras.controller.ComprasController
import etec.compras.exception.CuponInvalidoException
import etec.compras.service.ProcesadorDeComprasService
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.extensions.spring.SpringExtension
import io.mockk.every
import io.mockk.verify
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@WebMvcTest(ComprasController::class)
class ComprasControllerSliceTest(
    private val mockMvc: MockMvc,
    @MockkBean private val procesadorService: ProcesadorDeComprasService
) : BehaviorSpec({

    // ---------- Criterio C: consulta de descuentos ----------
    Given("el endpoint GET /api/compras/calcular-descuento") {

        When("se consulta con subtotal=100.0 y cupon=PRIMERA_COMPRA") {
            every {
                procesadorService.calcularMontoFinal(100.0, "PRIMERA_COMPRA")
            } returns 85.0

            val resultado = mockMvc.get("/api/compras/calcular-descuento") {
                param("subtotal", "100.0")
                param("cupon", "PRIMERA_COMPRA")
            }

            Then("responde 200 OK con el JSON {\"montoFinal\": 85.0}") {
                resultado.andExpect {
                    status { isOk() }
                    jsonPath("$.montoFinal") { value(85.0) }
                }
                verify(exactly = 1) {
                    procesadorService.calcularMontoFinal(100.0, "PRIMERA_COMPRA")
                }
            }
        }
    }

    // ---------- Criterio D: cupones inexistentes ----------
    Given("el endpoint GET /api/compras/calcular-descuento") {

        When("se envía un cupón que no existe (cupon=INVENTADO)") {
            every {
                procesadorService.calcularMontoFinal(100.0, "INVENTADO")
            } throws CuponInvalidoException("El cupón proporcionado no existe")

            val resultado = mockMvc.get("/api/compras/calcular-descuento") {
                param("subtotal", "100.0")
                param("cupon", "INVENTADO")
            }

            Then("responde 400 Bad Request con {\"error\": \"El cupón proporcionado no existe\"}") {
                resultado.andExpect {
                    status { isBadRequest() }
                    jsonPath("$.error") { value("El cupón proporcionado no existe") }
                }
            }
        }
    }
}) {
    override fun extensions() = listOf(SpringExtension)
}
```

> `@WebMvcTest` incluye automáticamente el `@RestControllerAdvice` (`ManejadorDeErrores`), por eso el `throws` del mock termina en un `400` con el JSON de error.

---

## PARTE 3: Test de Integración Global, End-to-End

**Archivo: `ProcesamientoDeComprasIntegrationTest.kt`** (en `src/test/kotlin/etec/compras/`). Se levanta el contexto completo de Spring. **No hay `@MockkBean` ni `every`**: Controller → Service → Repositorio → Dominio colaboran de verdad.

```kotlin
package etec.compras

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.extensions.spring.SpringExtension
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@SpringBootTest
@AutoConfigureMockMvc
class ProcesamientoDeComprasIntegrationTest(
    private val mockMvc: MockMvc
) : BehaviorSpec({

    Given("un cliente que compra por un subtotal de 1000.0") {

        And("aplica el cupón BLACK_FRIDAY") {

            When("consulta GET /api/compras/calcular-descuento") {
                val resultado = mockMvc.get("/api/compras/calcular-descuento") {
                    param("subtotal", "1000.0")
                    param("cupon", "BLACK_FRIDAY")
                }

                Then("responde 200 OK con un montoFinal de 700.0") {
                    resultado.andExpect {
                        status { isOk() }
                        jsonPath("$.montoFinal") { value(700.0) }
                    }
                }
            }
        }

        And("aplica un cupón inexistente") {

            When("consulta GET /api/compras/calcular-descuento") {
                val resultado = mockMvc.get("/api/compras/calcular-descuento") {
                    param("subtotal", "1000.0")
                    param("cupon", "INVENTADO")
                }

                Then("responde 400 Bad Request con el mensaje de error de negocio") {
                    resultado.andExpect {
                        status { isBadRequest() }
                        jsonPath("$.error") { value("El cupón proporcionado no existe") }
                    }
                }
            }
        }
    }
}) {
    override fun extensions() = listOf(SpringExtension)
}
```

---

## Comandos para ejecutar los tests

```bash
# Todos los tests
./mvnw test

# Solo una parte
./mvnw test -Dtest=ProcesadorDeComprasUnitTest
./mvnw test -Dtest=ComprasControllerSliceTest
./mvnw test -Dtest=ProcesamientoDeComprasIntegrationTest
```
