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

## CODIGO DE PRODUCCION (lo que los tests necesitan para compilar)

**Archivo nuevo: `CuponInvalidoException.kt`** (carpeta `service`):

```kotlin
package springBoot_Testing.service

class CuponInvalidoException(mensaje: String) : RuntimeException(mensaje)
```

**Archivo nuevo: `CuponRepository.kt`** (carpeta `service`). Tiene el modelo `Cupon`, la interfaz que se mockea en el test unitario y la implementacion real que usa el test de integracion:

```kotlin
package springBoot_Testing.service

import org.springframework.stereotype.Repository

data class Cupon(val codigo: String, val porcentaje: Double, val montoMinimo: Double = 0.0)

interface CuponRepository {
    fun buscarPorCodigo(codigo: String): Cupon?
}

@Repository
class CuponRepositoryEnMemoria : CuponRepository {

    private val cupones = mapOf(
        "PRIMERA_COMPRA" to Cupon("PRIMERA_COMPRA", 0.15),
        "BLACK_FRIDAY" to Cupon("BLACK_FRIDAY", 0.30, 500.0),
    )

    override fun buscarPorCodigo(codigo: String): Cupon? {
        return cupones[codigo]
    }
}
```

**Archivo nuevo: `ProcesadorDeComprasService.kt`** (carpeta `service`):

```kotlin
package springBoot_Testing.service

import org.springframework.stereotype.Service

@Service
class ProcesadorDeComprasService(
    private val cuponRepository: CuponRepository
) {

    fun calcularMontoFinal(subtotal: Double, codigoCupon: String): Double {
        // Precondicion: el monto total tiene que ser mayor a cero
        if (subtotal <= 0) {
            throw PrecondicionInvalidaException("El monto total de la compra debe ser mayor a cero")
        }

        // El cupon tiene que existir
        val cupon = cuponRepository.buscarPorCodigo(codigoCupon)
            ?: throw CuponInvalidoException("El cupón proporcionado no existe")

        // BLACK_FRIDAY solo es valido si el subtotal supera los 500.0
        if (subtotal <= cupon.montoMinimo) {
            throw CuponInvalidoException("El cupón no es válido para este monto")
        }

        return subtotal * (1 - cupon.porcentaje)
    }
}
```

Si el cupon exige un minimo y no se cumple, el enunciado no dice que pasa. Aca se rechaza con `CuponInvalidoException`. Si el profe pide que simplemente no aplique descuento, cambia el `throw` de ese `if` por `return subtotal`.

**Archivo nuevo: `ComprasController.kt`** (carpeta `controlador`):

```kotlin
package springBoot_Testing.controlador

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import springBoot_Testing.dto.DescuentoResponseDto
import springBoot_Testing.service.ProcesadorDeComprasService

@RestController
@RequestMapping("/api/compras")
class ComprasController(
    private val procesadorService: ProcesadorDeComprasService
) {

    @GetMapping("/calcular-descuento")
    fun calcularDescuento(
        @RequestParam("subtotal") subtotal: Double,
        @RequestParam("cupon") cupon: String
    ): ResponseEntity<DescuentoResponseDto> {
        val montoFinal = procesadorService.calcularMontoFinal(subtotal, cupon)
        return ResponseEntity.ok(DescuentoResponseDto(montoFinal = montoFinal))
    }
}
```

**Archivo: `GlobalExceptionHandler.kt`** (carpeta `controlador`). Ya existe. Hace falta sumarle el manejo del cupon inexistente (Criterio D). Agrega este `import` junto a los otros:

```kotlin
import springBoot_Testing.service.CuponInvalidoException
```

Y este metodo **al final de la clase, antes de la ultima `}`**:

```kotlin
    @ExceptionHandler(CuponInvalidoException::class)
    fun manejarCuponInvalido(ex: CuponInvalidoException): ResponseEntity<ErrorResponseDto> {
        val cuerpoError = ErrorResponseDto(error = ex.message ?: "Cupón inválido")
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cuerpoError)
    }
```

---

## PARTE 1: Pruebas unitarias puras (Criterios A y B)

**Archivo nuevo: `ProcesadorDeComprasUnitTest.kt`** (carpeta de tests `service`). Sin Spring, con `mockk()` para `CuponRepository`:

```kotlin
package springBoot_Testing.service

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk

class ProcesadorDeComprasUnitTest : BehaviorSpec({

    // Doble de prueba: el repositorio real NUNCA se usa en este test
    val cuponRepository = mockk<CuponRepository>()
    val procesador = ProcesadorDeComprasService(cuponRepository)

    // ---------- Criterio A ----------
    Given("un servicio de procesamiento de compras") {

        When("se intenta procesar una orden con un monto total de 0.0") {
            Then("debe lanzar PrecondicionInvalidaException con el mensaje esperado") {
                val excepcion = shouldThrow<PrecondicionInvalidaException> {
                    procesador.calcularMontoFinal(0.0, "PRIMERA_COMPRA")
                }
                excepcion.message shouldBe "El monto total de la compra debe ser mayor a cero"
            }
        }

        When("se intenta procesar una orden con un monto total negativo (-50.0)") {
            Then("debe lanzar PrecondicionInvalidaException con el mensaje esperado") {
                val excepcion = shouldThrow<PrecondicionInvalidaException> {
                    procesador.calcularMontoFinal(-50.0, "PRIMERA_COMPRA")
                }
                excepcion.message shouldBe "El monto total de la compra debe ser mayor a cero"
            }
        }
    }

    // ---------- Criterio B ----------
    Given("un carrito con un subtotal de 600.0 y el cupón BLACK_FRIDAY") {
        every {
            cuponRepository.buscarPorCodigo("BLACK_FRIDAY")
        } returns Cupon("BLACK_FRIDAY", 0.30, 500.0)

        When("se calcula el monto final de la compra") {
            val montoFinal = procesador.calcularMontoFinal(600.0, "BLACK_FRIDAY")

            Then("se aplica el 30% de descuento y el total es 420.0") {
                montoFinal shouldBe 420.0
            }
        }
    }
})
```

---

## PARTE 2: Test de capa focalizado, slice test (Criterios C y D)

**Archivo nuevo: `ComprasControllerSliceTest.kt`** (carpeta de tests `controlador`). `@WebMvcTest` con el servicio mockeado por `@MockkBean`:

```kotlin
package springBoot_Testing.controlador

import com.ninjasquad.springmockk.MockkBean
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import springBoot_Testing.service.CuponInvalidoException
import springBoot_Testing.service.ProcesadorDeComprasService

@WebMvcTest(ComprasController::class)
class ComprasControllerSliceTest(
    private val navegador: MockMvc,
    @MockkBean private val procesadorService: ProcesadorDeComprasService,
) : BehaviorSpec({

    Given("el endpoint GET /api/compras/calcular-descuento") {

        // ---------- Criterio C: flujo exitoso ----------
        And("un subtotal de 100.0 con el cupón PRIMERA_COMPRA") {
            every {
                procesadorService.calcularMontoFinal(100.0, "PRIMERA_COMPRA")
            } returns 85.0

            When("se consulta con subtotal=100.0 y cupon=PRIMERA_COMPRA") {
                val respuesta = navegador.perform(
                    get("/api/compras/calcular-descuento")
                        .param("subtotal", "100.0")
                        .param("cupon", "PRIMERA_COMPRA")
                )

                Then("la API responde con status 200 OK") {
                    respuesta.andExpect(status().isOk)
                }

                And("el cuerpo JSON contiene montoFinal igual a 85.0") {
                    respuesta.andExpect(jsonPath("$.montoFinal").value(85.0))
                }
            }
        }

        // ---------- Criterio D: cupon inexistente ----------
        And("un cupón que no existe (INVENTADO)") {
            every {
                procesadorService.calcularMontoFinal(100.0, "INVENTADO")
            } throws CuponInvalidoException("El cupón proporcionado no existe")

            When("se consulta con subtotal=100.0 y cupon=INVENTADO") {
                val respuesta = navegador.perform(
                    get("/api/compras/calcular-descuento")
                        .param("subtotal", "100.0")
                        .param("cupon", "INVENTADO")
                )

                Then("la API responde con status 400 Bad Request") {
                    respuesta.andExpect(status().isBadRequest)
                }

                And("el JSON incluye el campo error con el mensaje esperado") {
                    respuesta.andExpect(jsonPath("$.error").value("El cupón proporcionado no existe"))
                }
            }
        }
    }
})
```

---

## PARTE 3: Test de integracion global (end-to-end)

**Archivo nuevo: `ProcesamientoDeComprasIntegrationTest.kt`** (carpeta de tests `controlador`). **Sin `@MockkBean` y sin `every`**: usa el servicio y el repositorio reales.

```kotlin
package springBoot_Testing.controlador

import io.kotest.core.spec.style.BehaviorSpec
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class ProcesamientoDeComprasIntegrationTest(
    private val navegador: MockMvc
) : BehaviorSpec({

    Given("el sistema completo funcionando con sus servicios y reglas reales") {

        When("un cliente compra por un subtotal de 1000.0 aplicando el cupón BLACK_FRIDAY") {
            val respuesta = navegador.perform(
                get("/api/compras/calcular-descuento")
                    .param("subtotal", "1000.0")
                    .param("cupon", "BLACK_FRIDAY")
            )

            Then("todas las capas colaboran y la API responde 200 OK") {
                respuesta.andExpect(status().isOk)
            }

            And("el montoFinal es 700.0") {
                respuesta.andExpect(jsonPath("$.montoFinal").value(700.0))
            }
        }
    }
})
```

---

## RESUMEN RAPIDO (para no perderte en el examen)

| Parte | Clase de test | Anotaciones | Mock | Criterios |
|-------|---------------|-------------|------|-----------|
| 1 | `ProcesadorDeComprasUnitTest` | ninguna (sin Spring) | `mockk<CuponRepository>()` + `every` | A, B |
| 2 | `ComprasControllerSliceTest` | `@WebMvcTest(ComprasController::class)` | `@MockkBean` + `every ... returns / throws` | C, D |
| 3 | `ProcesamientoDeComprasIntegrationTest` | `@SpringBootTest` + `@AutoConfigureMockMvc` | **ninguno** | caso de $1000 con BLACK_FRIDAY |

**Si algo no compila, mira esto primero:**

- `shouldThrow` se importa de `io.kotest.assertions.throwables.shouldThrow`.
- `@MockkBean` es de `com.ninjasquad.springmockk.MockkBean`.
- En Spring Boot 4, `@WebMvcTest` y `@AutoConfigureMockMvc` estan en `org.springframework.boot.webmvc.test.autoconfigure`.
- Todos los archivos en el mismo package `springBoot_Testing...`, si no, `@SpringBootTest` no encuentra la aplicacion.
