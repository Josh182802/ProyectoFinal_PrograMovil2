package com.example.jh_08907_fr.ui.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordUtils {

    private const val ITERACIONES = 120000
    private const val LONGITUD_HASH = 256

    fun generarSalt(): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        return Base64.encodeToString(
            salt,
            Base64.NO_WRAP
        )
    }

    fun generarHash(clave: String, saltTexto: String): String {
        val salt = Base64.decode(
            saltTexto,
            Base64.NO_WRAP
        )

        val especificacion = PBEKeySpec(
            clave.toCharArray(),
            salt,
            ITERACIONES,
            LONGITUD_HASH
        )

        val fabrica = SecretKeyFactory.getInstance(
            "PBKDF2WithHmacSHA256"
        )

        val hash = fabrica.generateSecret(
            especificacion
        ).encoded

        especificacion.clearPassword()

        return Base64.encodeToString(
            hash,
            Base64.NO_WRAP
        )
    }

    fun verificarClave(
        clave: String,
        salt: String,
        hashGuardado: String
    ): Boolean {

        val hashCalculado = generarHash(
            clave,
            salt
        )

        return MessageDigest.isEqual(
            Base64.decode(hashCalculado, Base64.NO_WRAP),
            Base64.decode(hashGuardado, Base64.NO_WRAP)
        )
    }
}
