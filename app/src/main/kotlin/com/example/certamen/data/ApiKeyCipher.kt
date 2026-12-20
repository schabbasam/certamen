package com.example.certamen.data

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val KEY_ALIAS = "certamen_api_key"
// without this provider name, android creates
// a normal software key istead of a Keystore key
private const val PROV_NAME = "AndroidKeyStore"

class ApiKeyCipher {

    // helper function for the key
    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(PROV_NAME)
        keyStore.load(null)

        if (!keyStore.containsAlias(KEY_ALIAS)) {
            val keyGen =
                KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES,
                    PROV_NAME,
                )
            val keySpec =
                KeyGenParameterSpec.Builder(
                        KEY_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                    )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()

            keyGen.init(keySpec)
            keyGen.generateKey()
        }

        return keyStore.getKey(KEY_ALIAS, null) as SecretKey
    }

    fun encrypt(plain: String): String {
        require(plain.isNotBlank())

        val key = getOrCreateKey()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)

        // encode the data
        val cipherText = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val ivBase64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val cipherTextBase64 = Base64.encodeToString(cipherText, Base64.NO_WRAP)

        return "${ivBase64}:${cipherTextBase64}"
    }

    fun decrypt(blob: String): String? = runCatching {
        val (iv, cipherText) = blob.split(":").map { Base64.decode(it, Base64.NO_WRAP) }

        val key = getOrCreateKey()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))

        cipher.doFinal(cipherText).toString(Charsets.UTF_8)
    }
        .getOrNull()
}
