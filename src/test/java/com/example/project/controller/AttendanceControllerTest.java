package com.example.project.controller;

import com.example.project.model.AttendanceRecord;
import com.example.project.model.AttendanceSoapData;
import com.example.project.model.AttendanceReportLog;
import com.example.project.service.AttendanceService;
import com.example.project.service.EmailService;
import com.example.project.service.WeeklyAttendanceReportService;
import com.example.project.service.AttendanceReportLogService;
import com.example.project.soap.SoapClient;
import com.example.project.soap.SoapParser;
import jakarta.xml.soap.SOAPMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendanceControllerTest {

    @Mock
    private AttendanceService attendanceService;

    @Mock
    private SoapClient soapClient;

    @Mock
    private EmailService emailService;

    @Mock
    private WeeklyAttendanceReportService weeklyReportService;

    @Mock
    private AttendanceReportLogService reportLogService;

    @InjectMocks
    private AttendanceController attendanceController;

    private SOAPMessage mockSoapMessage;

    @BeforeEach
    void setUp() {
        mockSoapMessage = mock(SOAPMessage.class);
    }

    // ==================== fetchAttendance tests ====================

    @Test
    void fetchAttendance_withDateParam_callsSoapWithGivenDate() throws Exception {
        String date = "2024-01-15";
        List<AttendanceSoapData> soapData = new ArrayList<>();
        List<AttendanceRecord> records = new ArrayList<>();
        AttendanceRecord record = new AttendanceRecord();
        records.add(record);

        when(soapClient.callSoap(date, date)).thenReturn(mockSoapMessage);
        when(attendanceService.processSoapData(anyList())).thenReturn(records);

        try (MockedStatic<SoapParser> soapParserMock = mockStatic(SoapParser.class)) {
            soapParserMock.when(() -> SoapParser.parse(mockSoapMessage)).thenReturn(soapData);

            List<AttendanceRecord> result = attendanceController.fetchAttendance(date);

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(soapClient).callSoap(date, date);
        }
    }

    @Test
    void fetchAttendance_withNullDate_usesTodayDate() throws Exception {
        String today = LocalDate.now().toString();
        List<AttendanceSoapData> soapData = new ArrayList<>();
        List<AttendanceRecord> records = new ArrayList<>();

        when(soapClient.callSoap(today, today)).thenReturn(mockSoapMessage);
        when(attendanceService.processSoapData(anyList())).thenReturn(records);

        try (MockedStatic<SoapParser> soapParserMock = mockStatic(SoapParser.class)) {
            soapParserMock.when(() -> SoapParser.parse(mockSoapMessage)).thenReturn(soapData);

            List<AttendanceRecord> result = attendanceController.fetchAttendance(null);

            assertNotNull(result);
            verify(soapClient).callSoap(today, today);
        }
    }

    @Test
    void fetchAttendance_whenSoapClientThrows_propagatesException() throws Exception {
        String date = "2024-01-15";
        when(soapClient.callSoap(date, date)).thenThrow(new RuntimeException("SOAP error"));

        assertThrows(RuntimeException.class, () -> attendanceController.fetchAttendance(date));
    }

    @Test
    void fetchAttendance_returnsEmptyList_whenNoRecords() throws Exception {
        String date = "2024-01-15";
        List<AttendanceSoapData> soapData = new ArrayList<>();
        List<AttendanceRecord> emptyRecords = new ArrayList<>();

        when(soapClient.callSoap(date, date)).thenReturn(mockSoapMessage);
        when(attendanceService.processSoapData(anyList())).thenReturn(emptyRecords);

        try (MockedStatic<SoapParser> soapParserMock = mockStatic(SoapParser.class)) {
            soapParserMock.when(() -> SoapParser.parse(mockSoapMessage)).thenReturn(soapData);

            List<AttendanceRecord> result = attendanceController.fetchAttendance(date);

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    // ==================== getAttendance tests ====================

    @Test
    void getAttendance_dailyType_returnsRecordsAndSummary() throws Exception {
        String date = "2024-01-15";
        List<AttendanceSoapData> soapData = new ArrayList<>();
        List<AttendanceRecord> records = new ArrayList<>();
        AttendanceRecord r1 = new AttendanceRecord();
        AttendanceRecord r2 = new AttendanceRecord();
        records.add(r1);
        records.add(r2);

        when(soapClient.callSoap(date, date)).thenReturn(mock