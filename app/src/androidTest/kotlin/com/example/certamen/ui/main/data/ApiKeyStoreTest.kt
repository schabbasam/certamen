package com.example.certamen.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EncryptionTest {

    @Test
    fun encryptionTest() {
        runBlocking {
            val store = ApiKeyStore(ApplicationProvider.getApplicationContext())

            try {
                store.save("round-trip-test")
                assertEquals("round-trip-test", store.read())

                store.clear()
                assertNull(store.read())

                // also try saving something multiple times
                store.save("round-trip-test")
                store.save("round-trip-test")
                assertEquals("round-trip-test", store.read())
            } finally {
                store.clear()
            }
        }
    }
}
