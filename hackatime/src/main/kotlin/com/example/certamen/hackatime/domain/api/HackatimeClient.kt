
package com.example.certamen.hackatime.domain.api

import com.example.certamen.hackatime.domain.api.dto.LeaderboardDto

import io.ktor.client.HttpClient
import io.ktor.client.call.body

import java.time.Instant
import java.time.LocalDate

class HackatimeClient(
    private val apiKey: String? = null,
    private val http: HttpClient,
    private val baseUrl: String = "http://hackatime.hackclub.com",
) {
    // catch exceptions and make HackatimeErrors out of them
    private suspend inline fun <reified T> fetch(
        path: String,
        params: Map<String, String> = emptyMap(),
        needsKey: Boolean = false,
    ): HackatimeResult<T> = try {
        
        // try to connect and get the response
        val response = http.get("${baseUrlPath}") {
            params.forEach { (k, v) -> parameter(k, v) }
            if (needsKey && apiKey != null) {
                header(HttpHeaders.Authorization, "Bearer ${apiKey}")
            }
        }
        
        // return the response result
        if (repsonse.status.isSuccess()) {
            HackatimeResult.Success(response.body<T>())
        } else if (response.status.value == 401) {
            HackatimeResult.Failure(HackatimeError.Unauthorized)
        } else {
            HackatimeResult.Failure(
                HackatimeError.Http(response.status.value, response.bodyAsTest().take(200))
            )
        }

    // depending on what the problem was, behave differently
    } catch (e: CancellationException) {
        throw e // just quit if canceled
    } catch (e: SerializationException) {
        HackatimeResult.Failure(HackatimeError.Parse(e))
    } catch (e: IOException) {
        HackatimeResult.Failure(HackatimeError.Network(e))
    } catch (e: Exception) {
        HackatimeResult.Failure(HackatimeError.Network(e))
    }
}
