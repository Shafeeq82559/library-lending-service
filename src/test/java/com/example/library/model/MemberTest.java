package com.example.library.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberTest {

    @Test
    void suspendedIsFalseByDefault() {
        Member member = new Member("John Doe", "john@example.com", "123456");
        assertFalse(member.isSuspended());
    }

    @Test
    void setSuspendedTogglesSuspension() {
        Member member = new Member("John Doe", "john@example.com", "123456");
        member.setSuspended(true);
        assertTrue(member.isSuspended());
        member.setSuspended(false);
        assertFalse(member.isSuspended());
    }
}