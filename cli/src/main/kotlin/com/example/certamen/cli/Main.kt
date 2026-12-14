
package com.example.certamen.cli

// :hackatime api imports
import com.example.certamen.hackatime.domain.api.HackatimeClient
import com.example.certamen.hackatime.domain.api.HackatimeError
import com.example.certamen.hackatime.domain.api.HackatimeResult
import com.example.certamen.hackatime.domain.api.configureHackatime

import io.ktor.client.HttpClient
// cio is ktor's coroutine-based io engine
import io.ktor.client.engine.cio.CIO

import kotlinx.coroutines.runBlocking
import kotlin.system.exitProcess

// runBlocking is a kotlin coroutines builder function
fun main(args: Array<String>) = runBlocking {

    // get api key from environment variable
    val key = System.getenv("HACKATIME_API_KEY")
    if (key.isNullorBlank()) {
        System.err.println("HACKATIME_API_KEY is not set")
        exitProcess(1) // 1 = a problem occurred
    }
    
    HttpClient(CIO) { configureHackatime() }.use { http ->
        val client = HackatimeClient(key, http)
        
        when (args.firstOrNull()) {
            "today" -> today(client)
            "board" -> board(client, args.getOrNull(1)?.toLongOrNull())
            else -> {
                System.err.println("usage: cli today | cli board [id]")
                exitProcess(1)
            }
        }
    }
}

private suspend fun today(client: HackatimeClient) {
    val user = client.currentUser()
    if (user is HackatimeResult.Failure) return fail(user.error)

    val today = client.today()
    if (today is HackatimeResult.Failure) return fail(today.error)
    
    val status = today.value.toDomain()
    val info = user.value.toDomain()
    val date = Localdate.now(info.zone)

    println("${date}  ${formatDuration(status.totalSeconds)}")
}

private suspend fun board(client: HackatimeClient) {

}

private fun fail(error: HackatimeError): Nothing {
    System.err.println(
        when (error) {
            is HackatimeError.Unauthorized -> "Key rejected"
            is HackatimeError.Http -> "HTTP ${error.code}: ${error.message}"
            is HackatimeError.Network -> "Network: ${error.cause.message}"
            is HackatimeError.Parse -> "Parse: ${error.cause.message}"
        }
    )
    exitProcess(1)
}
