package com.gshanka.ding.sms

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Telephony
import com.gshanka.ding.data.Message
import com.gshanka.ding.data.MessageConnector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SmsMessageConnector(
    private val context: Context
) : MessageConnector {
    override val id: String = "sms"
    override val label: String = "SMS"

    override suspend fun loadMessages(): List<Message> = withContext(Dispatchers.IO) {
        if (context.checkSelfPermission(Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            throw SecurityException("READ_SMS permission is not granted")
        }

        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
            Telephony.Sms.TYPE,
            Telephony.Sms.READ
        )

        context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            projection,
            null,
            null,
            Telephony.Sms.DATE + " DESC"
        )?.use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(cursor.toMessage())
                }
            }
        } ?: emptyList()
    }

    private fun android.database.Cursor.toMessage(): Message {
        val address = getString(getColumnIndexOrThrow(Telephony.Sms.ADDRESS)) ?: "Unknown"
        val type = getInt(getColumnIndexOrThrow(Telephony.Sms.TYPE))
        val outgoing = type == Telephony.Sms.MESSAGE_TYPE_SENT ||
            type == Telephony.Sms.MESSAGE_TYPE_OUTBOX

        return Message(
            id = "sms:" + getLong(getColumnIndexOrThrow(Telephony.Sms._ID)),
            connectorId = id,
            conversationId = address,
            sender = if (outgoing) "Me" else address,
            body = getString(getColumnIndexOrThrow(Telephony.Sms.BODY)) ?: "",
            timestamp = getLong(getColumnIndexOrThrow(Telephony.Sms.DATE)),
            outgoing = outgoing,
            read = getInt(getColumnIndexOrThrow(Telephony.Sms.READ)) == 1
        )
    }
}
