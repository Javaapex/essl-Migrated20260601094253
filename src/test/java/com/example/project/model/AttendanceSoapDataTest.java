package com.example.project.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class AttendanceSoapDataTest {

    private AttendanceSoapData attendanceSoapData;

    @BeforeEach
    void setUp() {
        attendanceSoapData = new AttendanceSoapData();
    }

    // --- getUserId / setUserId ---

    @Test
    void testSetAndGetUserId_normalValue() {
        attendanceSoapData.setUserId("user123");
        assertEquals("user123", attendanceSoapData.getUserId());
    }

    @Test
    void testSetAndGetUserId_nullValue() {
        attendanceSoapData.setUserId(null);
        assertNull(attendanceSoapData.getUserId());
    }

    @Test
    void testSetAndGetUserId_emptyString() {
        attendanceSoapData.setUserId("");
        assertEquals("", attendanceSoapData.getUserId());
    }

    // --- getUserName / setUserName ---

    @Test
    void testSetAndGetUserName_normalValue() {
        attendanceSoapData.setUserName("John Doe");
        assertEquals("John Doe", attendanceSoapData.getUserName());
    }

    @Test
    void testSetAndGetUserName_nullValue() {
        attendanceSoapData.setUserName(null);
        assertNull(attendanceSoapData.getUserName());
    }

    @Test
    void testSetAndGetUserName_emptyString() {
        attendanceSoapData.setUserName("");
        assertEquals("", attendanceSoapData.getUserName());
    }

    // --- getTimeStamp / setTimeStamp ---

    @Test
    void testSetAndGetTimeStamp_normalValue() {
        attendanceSoapData.setTimeStamp("2025-11-25T10:41:50");
        assertEquals("2025-11-25T10:41:50", attendanceSoapData.getTimeStamp());
    }

    @Test
    void testSetAndGetTimeStamp_nullValue() {
        attendanceSoapData.setTimeStamp(null);
        assertNull(attendanceSoapData.getTimeStamp());
    }

    @Test
    void testSetAndGetTimeStamp_emptyString() {
        attendanceSoapData.setTimeStamp("");
        assertEquals("", attendanceSoapData.getTimeStamp());
    }

    // --- getDirection / setDirection ---

    @Test
    void testSetAndGetDirection_in() {
        attendanceSoapData.setDirection("IN");
        assertEquals("IN", attendanceSoapData.getDirection());
    }

    @Test
    void testSetAndGetDirection_out() {
        attendanceSoapData.setDirection("OUT");
        assertEquals("OUT", attendanceSoapData.getDirection());
    }

    @Test
    void testSetAndGetDirection_nullValue() {
        attendanceSoapData.setDirection(null);
        assertNull(attendanceSoapData.getDirection());
    }

    // --- getTimeAsDateTime ---

    @Test
    void testGetTimeAsDateTime_validTimestamp() {
        attendanceSoapData.setTimeStamp("2025-11-25T10:41:50");
        LocalDateTime result = attendanceSoapData.getTimeAsDateTime();
        assertNotNull(result);
        assertEquals(LocalDateTime.of(2025, 11, 25, 10, 41, 50), result);
    }

    @Test
    void testGetTimeAsDateTime_differentValidTimestamp() {
        attendanceSoapData.setTimeStamp("2023-01-01T00:00:00");
        LocalDateTime result = attendanceSoapData.getTimeAsDateTime();
        assertNotNull(result);
        assertEquals(LocalDateTime.of(2023, 1, 1, 0, 0, 0), result);
    }

    @Test
    void testGetTimeAsDateTime_midnightTimestamp() {
        attendanceSoapData.setTimeStamp("2024-06-15T23:59:59");
        LocalDateTime result = attendanceSoapData.getTimeAsDateTime();
        assertNotNull(result);
        assertEquals(2024, result.getYear());
        assertEquals(6, result.getMonthValue());
        assertEquals(15, result.getDayOfMonth());
        assertEquals(23, result.getHour());
        assertEquals(59, result.getMinute());
        assertEquals(59, result.getSecond());
    }

    @Test
    void testGetTimeAsDateTime_nullTimestamp_throwsException() {
        attendanceSoapData.setTimeStamp(null);
        assertThrows(NullPointerException.class, () -> attendanceSoapData.getTimeAsDateTime());
    }

    @Test
    void testGetTimeAsDateTime_invalidTimestamp_throwsException() {
        attendanceSoapData.setTimeStamp("not-a-date");
        assertThrows(Exception.class, () -> attendanceSoapData.getTimeAsDateTime());
    }

    // --- getTimeOnly ---

    @Test
    void testGetTimeOnly_validTimestamp() {
        attendanceSoapData.setTimeStamp("2025-11-25T10:41:50");
        String result = attendanceSoapData.getTimeOnly();
        assertEquals("10:41", result);
    }

    @Test
    void testGetTimeOnly_midnight() {
        attendanceSoapData.setTimeStamp("2025-11-25T00:00:00");
        String result = attendanceSoapData.getTimeOnly();
        assertEquals("00:00", result);
    }

    @Test
    void testGetTimeOnly_endOfDay() {
        attendanceSoapData.setTimeStamp("2025-11-25T23:59:59");
        String result = attendanceSoapData.getTimeOnly();
        assertEquals("23:59", result);
    }