package com.gshanka.ding.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InboxRepositoryTest {
    @Test
    fun loadMessagesCombinesConnectorsAndSortsNewestFirst() = runTest {
        val older = message(id = "sms:1", connectorId = "sms", timestamp = 100)
        val newer = message(id = "chat:1", connectorId = "chat", timestamp = 200)
        val repository = InboxRepository(
            listOf(
                fakeConnector(connectorId = "sms", messages = listOf(older)),
                fakeConnector(connectorId = "chat", messages = listOf(newer))
            )
        )

        val messages = repository.loadMessages()

        assertEquals(listOf("chat:1", "sms:1"), messages.map { message -> message.id })
    }

    @Test
    fun loadMessagesWithoutConnectorsReturnsEmptyList() = runTest {
        val repository = InboxRepository(emptyList())

        assertTrue(repository.loadMessages().isEmpty())
    }

    private fun fakeConnector(
        connectorId: String,
        messages: List<Message>
    ): MessageConnector = object : MessageConnector {
        override val id: String = connectorId
        override val label: String = connectorId
        override suspend fun loadMessages(): List<Message> = messages
    }

    private fun message(
        id: String,
        connectorId: String,
        timestamp: Long
    ): Message = Message(
        id = id,
        connectorId = connectorId,
        conversationId = "conversation",
        sender = "Sender",
        body = "Hello",
        timestamp = timestamp,
        outgoing = false,
        read = true
    )
}
