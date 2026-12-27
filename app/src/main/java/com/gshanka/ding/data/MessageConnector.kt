package com.gshanka.ding.data

interface MessageConnector {
    val id: String
    val label: String

    suspend fun loadMessages(): List<Message>
}
