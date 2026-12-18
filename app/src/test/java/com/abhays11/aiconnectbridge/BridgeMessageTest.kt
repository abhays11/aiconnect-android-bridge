package com.abhays11.aiconnectbridge

import org.junit.Assert.*
import org.junit.Test

class BridgeMessageTest {
    @Test fun `parses ready`() {
        assertEquals(BridgeMessage.Ready, BridgeMessage.parse("""{"type":"ready"}"""))
    }

    @Test fun `parses error with defaults`() {
        val msg = BridgeMessage.parse("""{"type":"error"}""") as BridgeMessage.Error
        assertEquals("unknown", msg.code)
    }

    @Test fun `rejects non-https external links`() {
        assertNull(BridgeMessage.parse("""{"type":"openExternal","url":"intent://evil"}"""))
    }

    @Test fun `rejects garbage`() {
        assertNull(BridgeMessage.parse("not json"))
        assertNull(BridgeMessage.parse("""{"type":"nope"}"""))
    }
}
