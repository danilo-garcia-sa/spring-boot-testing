package springBoot_Testing.service

import org.springframework.stereotype.Service

@Service
class CalculadoraDeDescuentosService {

    // Usuarios con descuento configurado (el 123 tiene 25%)
    private val descuentosPorUsuario = mapOf("123" to 0.25)

    fun aplicarDescuentosSegunUsuario(userID: String, monto: Double): Double {
        // 1. Cláusula de guardia: verificación de la regla de negocio
        if (monto <= 0) {
            // 2. Si no cumple, "lanzamos" la alarma e interrumpimos la función
            throw PrecondicionInvalidaException("El monto debe ser mayor a cero")
        }

        // 3. Si el monto es válido, aplicamos el descuento del usuario (0% si no tiene)
        val descuento = descuentosPorUsuario[userID] ?: 0.0
        return monto * (1 - descuento)
    }
}
