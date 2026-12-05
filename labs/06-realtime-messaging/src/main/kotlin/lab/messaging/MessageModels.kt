package lab.messaging

enum class DeliveryState { PENDING, SENT, DELIVERED, READ, FAILED }

data class Message(
    val clientId: String,
    val serverId: String?,
    val conversationId: String,
    val senderId: String,
    val body: String,
    val localCreatedAtMillis: Long,
    val serverSequence: Long?,
    val state: DeliveryState,
)

enum class ConnectionState { CONNECTING, CONNECTED, DISCONNECTED }

data class MessagingState(
    val conversationId: String,
    val selfId: String,
    val messages: List<Message> = emptyList(),
    val connection: ConnectionState = ConnectionState.DISCONNECTED,
    val typingUserIds: Set<String> = emptySet(),
    val lastReadSequenceByUser: Map<String, Long> = emptyMap(),
    val lastServerSequence: Long = 0,
    val hasOlderHistory: Boolean = true,
)

sealed interface MessagingEvent {
    data object Connecting : MessagingEvent
    data object Connected : MessagingEvent
    data object Disconnected : MessagingEvent
    data class SendQueued(val message: Message) : MessagingEvent
    data class SendAcknowledged(val clientId: String, val serverId: String, val sequence: Long) : MessagingEvent
    data class Incoming(val message: Message) : MessagingEvent
    data class SendFailed(val clientId: String) : MessagingEvent
    data class TypingChanged(val userId: String, val typing: Boolean) : MessagingEvent
    data class ReadReceipt(val userId: String, val sequence: Long) : MessagingEvent
    data class OlderHistoryLoaded(val messages: List<Message>, val hasMore: Boolean) : MessagingEvent
}
