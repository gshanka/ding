package com.gshanka.ding.data

class InboxRepository(
    private val connectors: List<MessageConnector>
) {
    suspend fun loadMessages(): List<Message> = connectors
        .flatMap { connector -> connector.loadMessages() }
        .sortedByDescending { message -> message.timestamp }
}
