package com.example.certamen.cli

import com.example.certamen.hackatime.domain.api.HackatimeClient
import com.example.certamen.hackatime.domain.api.HackatimeError
import com.example.certamen.hackatime.domain.api.HackatimeResult
import com.example.certamen.hackatime.domain.api.configureHackatime
import com.example.certamen.hackatime.domain.api.toDomain
import com.example.certamen.hackatime.domain.formatDuration
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import java.time.LocalDate
import kotlin.system.exitProcess
import kotlinx.coroutines.runBlocking

fun main(args: Array<String>) = runBlocking {
    val key = System.getenv("HACKATIME_API_KEY")
    if (key.isNullOrBlank()) {
        System.err.println("HACKATIME_API_KEY is not set")
        exitProcess(1)
    }

    HttpClient(CIO) { configureHackatime() }
        .use { http ->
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
    val info =
        when (val user = client.currentUser()) {
            is HackatimeResult.Success -> user.value.data.toDomain()
            is HackatimeResult.Failure -> fail(user.error)
        }

    val status =
        when (val today = client.today()) {
            is HackatimeResult.Success -> today.value.data.toDomain()
            is HackatimeResult.Failure -> fail(today.error)
        }

    val date = LocalDate.now(info.zone)

    println("$date  ${formatDuration(status.totalSeconds)}")
}

private suspend fun board(client: HackatimeClient, friendId: Long?) {
    val meInfo =
        when (val me = client.currentUser()) {
            is HackatimeResult.Success -> me.value.data.toDomain()
            is HackatimeResult.Failure -> fail(me.error)
        }
    val myDisplayName = meInfo.displayName

    val entries =
        when (val board = client.dailyLeaderboard()) {
            is HackatimeResult.Success -> board.value.entries
            is HackatimeResult.Failure -> fail(board.error)
        }

    entries.take(10).forEach {
        println(
            "#${it.rank} ${it.user.username} ${formatDuration(it.totalSeconds)} (${it.user.id})"
        )
    }

    val myEntry = entries.firstOrNull { it.user.username.equals(myDisplayName, ignoreCase = true) }

    if (myEntry == null) {
        println("You are not on today's board.")
    } else {
        println("You #${myEntry.rank} ${formatDuration(myEntry.totalSeconds)}")
    }

    if (friendId != null) {
        val friend = entries.firstOrNull { it.user.id == friendId }
        if (friend == null) {
            println("id $friendId is not on today's board.")
        } else {
            println(
                "#${friend.rank} ${friend.user.username} ${formatDuration(friend.totalSeconds)} (${friend.user.id})"
            )
            if (myEntry != null) {
                val ahead = friend.totalSeconds > myEntry.totalSeconds
                println(if (ahead) "Ahead of you" else "Behind you")
            }
        }
    }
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
