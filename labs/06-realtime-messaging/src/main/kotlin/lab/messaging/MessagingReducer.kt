package lab.messaging

/**
 * Pure reducer: deterministic, replayable, and independent of Android, sockets, and storage.
 * Server IDs and client IDs are both deduplication keys because an echo may beat its ACK.
 */
object MessagingReducer {
    fun reduce(state: MessagingState, event: MessagingEvent): MessagingState {
        return when (event) {
            MessagingEvent.Connecting -> state.copy(connection = ConnectionState.CONNECTING)
            MessagingEvent.Connected -> state.copy(connection = ConnectionState.CONNECTED)
            MessagingEvent.Disconnected -> state.copy(connection = ConnectionState.DISCONNECTED)
            is MessagingEvent.SendQueued -> {
                require(event.message.conversationId == state.conversationId)
                require(event.message.senderId == state.selfId)
                if (state.messages.any { it.clientId == event.message.clientId }) state
                else state.copy(messages = sort(state.messages + event.message))
            }
            is MessagingEvent.SendAcknowledged -> {
                val current = state.messages.firstOrNull { it.clientId == event.clientId } ?: return state
                val merged = current.copy(serverId = event.serverId, serverSequence = event.sequence, state = DeliveryState.SENT)
                state.copy(
                    messages = sort(state.messages.filterNot { it.clientId == event.clientId || it.serverId == event.serverId } + merged),
                    lastServerSequence = maxOf(state.lastServerSequence, event.sequence),
                )
            }
            is MessagingEvent.Incoming -> {
                val incoming = event.message
                if (incoming.conversationId != state.conversationId) return state
                val existing = state.messages.firstOrNull {
                    (incoming.serverId != null && it.serverId == incoming.serverId) || (it.senderId == incoming.senderId && it.clientId == incoming.clientId)
                }
                val isOwnEcho = existing?.senderId == state.selfId &&
                    existing.clientId == incoming.clientId && incoming.senderId == state.selfId
                val merged = if (isOwnEcho) {
                    incoming.copy(
                        localCreatedAtMillis = existing!!.localCreatedAtMillis,
                        state = DeliveryState.SENT,
                    )
                } else incoming
                val retained = state.messages.filterNot {
                    (incoming.serverId != null && it.serverId == incoming.serverId) ||
                        (existing != null && it.senderId == existing.senderId && it.clientId == existing.clientId)
                }
                state.copy(
                    messages = sort(retained + merged),
                    lastServerSequence = maxOf(state.lastServerSequence, incoming.serverSequence ?: 0),
                )
            }
            is MessagingEvent.SendFailed -> state.copy(messages = state.messages.map {
                if (it.clientId == event.clientId && it.state == DeliveryState.PENDING) it.copy(state = DeliveryState.FAILED) else it
            })
            is MessagingEvent.TypingChanged -> state.copy(
                typingUserIds = if (event.typing) state.typingUserIds + event.userId else state.typingUserIds - event.userId,
            )
            is MessagingEvent.ReadReceipt -> state.copy(
                lastReadSequenceByUser = state.lastReadSequenceByUser +
                    (event.userId to maxOf(event.sequence, state.lastReadSequenceByUser[event.userId] ?: 0)),
                messages = state.messages.map {
                    if (it.senderId == state.selfId && (it.serverSequence ?: Long.MAX_VALUE) <= event.sequence)
                        it.copy(state = DeliveryState.READ) else it
                },
            )
            is MessagingEvent.OlderHistoryLoaded -> {
                val known = state.messages.mapNotNull { it.serverId }.toSet()
                val additions = event.messages.filter {
                    it.conversationId == state.conversationId && (it.serverId == null || it.serverId !in known)
                }
                state.copy(messages = sort(state.messages + additions), hasOlderHistory = event.hasMore)
            }
        }
    }

    private fun sort(messages: List<Message>): List<Message> =
        messages.distinctBy { it.serverId?.let { id -> "server:$id" } ?: "client:${it.senderId}:${it.clientId}" }
            .sortedWith(compareBy<Message>({ it.serverSequence ?: Long.MAX_VALUE }, { it.localCreatedAtMillis }))
}
