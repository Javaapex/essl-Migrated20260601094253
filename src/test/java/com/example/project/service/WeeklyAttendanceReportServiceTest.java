package com.example.project.service;

import com.example.project.model.AttendanceRecord;
import com.example.project.model.AttendanceSoapData;
import com.example.project.soap.SoapClient;
import com.example.project.soap.SoapParser;
import jakarta.xml.soap.SOAPMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WeeklyAttendanceReportServiceTest {

    @Mock
    private AttendanceService attendanceService;

    @Mock
    private SoapClient soapClient;

    @Mock
    private EmailService emailService;

    @Mock
    private SOAPMessage soapMessage;

    private WeeklyAttendanceReportService service;

    @BeforeEach
    void setUp() {
        service = new WeeklyAttendanceReportService(attendanceService, soapClient, emailService);
    }

    // -------------------------------------------------------------------------
    // Helper: build a minimal AttendanceRecord
    // -------------------------------------------------------------------------
    private AttendanceRecord makeRecord(String userId, String userName, LocalDate date, String duration) {
        AttendanceRecord r = new AttendanceRecord();
        r.setUserId(userId);
        r.setUserName(userName);
        r.setDate(date);
        r.setDuration(duration);
        return r;
    }

    // -------------------------------------------------------------------------
    // buildWeeklyReportHtml – basic structure
    // -------------------------------------------------------------------------

    @Test
    void buildWeeklyReportHtml_returnsHtmlContainingTableAndSummary() throws Exception {
        LocalDate monday = LocalDate.of(2024, 1, 1);
        LocalDate sunday = LocalDate.of(2024, 1, 7);

        when(soapClient.callSoap(monday.toString(), sunday.toString())).thenReturn(soapMessage);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(soapMessage)).thenReturn(Collections.emptyList());
            when(attendanceService.processSoapData(anyList())).thenReturn(Collections.emptyList());

            String html = service.buildWeeklyReportHtml(monday, sunday);

            assertNotNull(html);
            assertTrue(html.contains("<table"), "HTML should contain a table element");
            assertTrue(html.contains("</table>"), "HTML should close the table element");
            assertTrue(html.contains("Dear Team"), "HTML should contain greeting");
            assertTrue(html.contains("Weekly Attendance Report"), "HTML should contain report title");
            assertTrue(html.contains("Total Employees: 0"), "HTML should show 0 employees when no records");
        }
    }

    @Test
    void buildWeeklyReportHtml_containsCorrectDateRangeInSubjectAndBody() throws Exception {
        LocalDate monday = LocalDate.of(2024, 3, 4);
        LocalDate sunday = LocalDate.of(2024, 3, 10);

        when(soapClient.callSoap(monday.toString(), sunday.toString())).thenReturn(soapMessage);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(soapMessage)).thenReturn(Collections.emptyList());
            when(attendanceService.processSoapData(anyList())).thenReturn(Collections.emptyList());

            String html = service.buildWeeklyReportHtml(monday, sunday);

            assertTrue(html.contains("04/03/2024"), "HTML should contain formatted start date");
            assertTrue(html.contains("10/03/2024"), "HTML should contain formatted end date");
        }
    }

    @Test
    void buildWeeklyReportHtml_showsCorrectTotalEmployeeCount() throws Exception {
        LocalDate monday = LocalDate.of(2024, 1, 1);
        LocalDate sunday = LocalDate.of(2024, 1, 7);

        AttendanceRecord r1 = makeRecord("1", "Alice", monday, "8hr 0m");
        AttendanceRecord r2 = makeRecord("2", "Bob", monday, "7hr 30m");

        when(soapClient.callSoap(monday.toString(), sunday.toString())).thenReturn(soapMessage);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(soapMessage)).thenReturn(Collections.emptyList());
            when(attendanceService.processSoapData(anyList())).thenReturn(Arrays.asList(r1, r2));

            String html = service.buildWeeklyReportHtml(monday, sunday);

            assertTrue(html.contains("Total Employees: 2"), "HTML should show 2 employees");
        }
    }

    // -------------------------------------------------------------------------
    // buildWeeklyReportHtml – red/yellow/lightblue summary counts
    // -------------------------------------------------------------------------

    @Test
    void buildWeeklyReportHtml_redCountCorrectForLowHours() throws Exception {
        LocalDate monday = LocalDate.of(2024, 1, 1);
        LocalDate sunday = LocalDate.of(2024, 1, 7);