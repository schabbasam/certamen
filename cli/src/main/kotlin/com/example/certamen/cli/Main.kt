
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

}

private suspend fun board(client: HackatimeClient) {

}


