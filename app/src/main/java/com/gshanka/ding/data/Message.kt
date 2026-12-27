package com.gshanka.ding.data

data class Message(
    val id: String,
    val connectorId: String,
    val conversationId: String,
    val sender: String,
    val body: String,
    val timestamp: Long,
    val outgoing: Boolean,
    val read: Boolean
)
