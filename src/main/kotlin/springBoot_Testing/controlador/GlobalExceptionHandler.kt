package springBoot_Testing.controlador

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import springBoot_Testing.dto.ErrorResponseDto
import springBoot_Testing.service.PrecondicionInvalidaException

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(PrecondicionInvalidaException::class)
    fun manejarPrecondicionInvalida(ex: PrecondicionInvalidaException): ResponseEntity<ErrorResponseDto> {
        val cuerpoError = ErrorResponseDto(error = ex.message ?: "Parámetros inválidos")
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cuerpoError)
    }
}
