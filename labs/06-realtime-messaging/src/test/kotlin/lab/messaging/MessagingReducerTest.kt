package lab.messaging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class MessagingReducerTest {
    private val initial = MessagingState(conversationId = "c1", selfId = "me")
    private fun msg(client: String, server: String? = null, sender: String = "me", seq: Long? = null, body: String = client) =
        Message(client, server, "c1", sender, body, client.hashCode().toLong(), seq, DeliveryState.PENDING)

    @Test fun optimisticSendIsDeduplicatedAndAckReplacesIt() {
        val queued = MessagingReducer.reduce(initial, MessagingEvent.SendQueued(msg("local-1")))
        val duplicate = MessagingReducer.reduce(queued, MessagingEvent.SendQueued(msg("local-1")))
        assertEquals(1, duplicate.messages.size)
        val ack = MessagingReducer.reduce(duplicate, MessagingEvent.SendAcknowledged("local-1", "server-1", 10))
        assertEquals(1, ack.messages.size)
        assertEquals("server-1", ack.messages.single().serverId)
        assertEquals(DeliveryState.SENT, ack.messages.single().state)
    }

    @Test fun websocketEchoBeforeAckConfirmsOptimisticMessage() {
        val queued = MessagingReducer.reduce(initial, MessagingEvent.SendQueued(msg("client-x")))
        val echo = msg("client-x", "server-x", seq = 2)
        val afterEcho = MessagingReducer.reduce(queued, MessagingEvent.Incoming(echo))
        assertEquals(1, afterEcho.messages.size)
        assertEquals("server-x", afterEcho.messages.single().serverId)
        assertEquals(DeliveryState.SENT, afterEcho.messages.single().state)

        val afterAck = MessagingReducer.reduce(afterEcho, MessagingEvent.SendAcknowledged("client-x", "server-x", 2))
        assertEquals(1, afterAck.messages.size)
        assertEquals(DeliveryState.SENT, afterAck.messages.single().state)
    }

    @Test fun clientIdsAreScopedToSenderWhenReconcilingEchoes() {
        val own = msg("same-client-id")
        val other = msg("same-client-id", sender = "other", seq = 3)
        val state = MessagingReducer.reduce(
            MessagingReducer.reduce(initial, MessagingEvent.SendQueued(own)),
            MessagingEvent.Incoming(other),
        )
        assertEquals(2, state.messages.size)
        assertEquals(setOf("me", "other"), state.messages.map { it.senderId }.toSet())
    }

    @Test fun duplicateServerEventsAreIgnoredAndMessagesStayOrdered() {
        val one = msg("a", "s1", sender = "other", seq = 1)
        val two = msg("b", "s2", sender = "other", seq = 2)
        val state = listOf(two, one, one).fold(initial) { acc, item ->
            MessagingReducer.reduce(acc, MessagingEvent.Incoming(item))
        }
        assertEquals(listOf("s1", "s2"), state.messages.map { it.serverId })
        assertEquals(2, state.messages.size)
    }

    @Test fun staleReadReceiptCannotMoveCursorBackwards() {
        val afterNew = MessagingReducer.reduce(initial, MessagingEvent.ReadReceipt("other", 50))
        val afterOld = MessagingReducer.reduce(afterNew, MessagingEvent.ReadReceipt("other", 12))
        assertEquals(50L, afterOld.lastReadSequenceByUser["other"])
    }

    @Test fun typingStateAndFailureAreExplicit() {
        val typing = MessagingReducer.reduce(initial, MessagingEvent.TypingChanged("other", true))
        assertEquals(setOf("other"), typing.typingUserIds)
        val queued = MessagingReducer.reduce(initial, MessagingEvent.SendQueued(msg("local")))
        val failed = MessagingReducer.reduce(queued, MessagingEvent.SendFailed("local"))
        assertEquals(DeliveryState.FAILED, failed.messages.single().state)
    }

    @Test fun incomingEventsWithoutServerIdsDoNotCollapseOtherOptimisticMessages() {
        val first = msg("local-1")
        val second = msg("local-2", sender = "other").copy(serverId = null)
        val state = MessagingReducer.reduce(
            MessagingReducer.reduce(initial, MessagingEvent.SendQueued(first)),
            MessagingEvent.Incoming(second),
        )
        assertEquals(setOf("local-1", "local-2"), state.messages.map { it.clientId }.toSet())
    }

    @Test fun eventsFromOtherConversationsAreIgnored() {
        val foreign = msg("foreign").copy(conversationId = "other")
        val state = MessagingReducer.reduce(initial, MessagingEvent.Incoming(foreign))
        assertSame(initial, state)
    }
}
