package com.example.certamen.data

import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.SecretKey

class ApiKeyCipher {
    fun encrypt(plain: String): String {
        require(plain.isNotBlank())

        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        val key = keyStore.getKey("certamen_api_key", null) as SecretKey
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")

        cipher.init(Cipher.ENCRYPT_MODE, key)
        cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val cipherText = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)

        return Base64(iv, NO_WRAP) + ":" + Base64(cipherText, NO_WRAP)
    }

    fun decrypt(blob: String): String? {}
}
