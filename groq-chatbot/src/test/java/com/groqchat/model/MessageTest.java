package com.groqchat.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MessageTest {

    @Test
    void factoryMethods_setCorrectRoles() {
        assertEquals("system",    Message.system("s").getRole());
        assertEquals("user",      Message.user("u").getRole());
        assertEquals("assistant", Message.assistant("a").getRole());
    }

    @Test
    void nullContent_throwsNPE() {
        assertThrows(NullPointerException.class, () -> Message.user(null));
    }

    @Test
    void equality_basedOnRoleAndContent() {
        Message a = Message.user("hello");
        Message b = Message.user("hello");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void toString_containsRoleAndContent() {
        String s = Message.assistant("hi").toString();
        assertTrue(s.contains("ASSISTANT"));
        assertTrue(s.contains("hi"));
    }
}
