package com.example.project.cron;

import com.example.project.controller.AttendanceController;
import com.example.project.service.WeeklyAttendanceReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendanceCronPMTest {

    @Mock
    private WeeklyAttendanceReportService weeklyReportService;

    @Mock
    private AttendanceController attendanceController;

    @InjectMocks
    private AttendanceCronPM attendanceCronPM;

    @BeforeEach
    void setUp() {
        // InjectMocks handles injection
    }

    // ===================== sendDailyEmail tests =====================

    @Test
    void sendDailyEmail_shouldCallAttendanceControllerWithCronSource() throws Exception {
        // Act
        attendanceCronPM.sendDailyEmail();

        // Assert
        verify(attendanceController, times(1))
                .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    @Test
    void sendDailyEmail_shouldPassNullForFirstThreeParams() throws Exception {
        // Act
        attendanceCronPM.sendDailyEmail();

        // Assert
        verify(attendanceController).sendAttendanceEmailHtml(
                isNull(), isNull(), isNull(), eq("Cron")
        );
    }

    @Test
    void sendDailyEmail_shouldNotPropagateExceptionWhenControllerThrows() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Email service down"))
                .when(attendanceController)
                .sendAttendanceEmailHtml(any(), any(), any(), any());

        // Act - should not throw
        attendanceCronPM.sendDailyEmail();

        // Assert - verify the controller was still called
        verify(attendanceController, times(1))
                .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    @Test
    void sendDailyEmail_shouldHandleCheckedExceptionFromController() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Checked-like exception"))
                .when(attendanceController)
                .sendAttendanceEmailHtml(any(), any(), any(), any());

        // Act - should not throw
        attendanceCronPM.sendDailyEmail();

        // Assert
        verify(attendanceController, times(1))
                .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    @Test
    void sendDailyEmail_shouldCompleteSuccessfullyWithNoExceptions() throws Exception {
        // Arrange
        doNothing().when(attendanceController)
                .sendAttendanceEmailHtml(any(), any(), any(), any());

        // Act & Assert - no exception thrown
        attendanceCronPM.sendDailyEmail();

        verify(attendanceController, times(1))
                .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    // ===================== sendWeeklyEmail tests =====================

    @Test
    void sendWeeklyEmail_shouldCallWeeklyReportServiceToGetWeekStart() throws Exception {
        // Arrange
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(java.time.DayOfWeek.MONDAY);
        when(weeklyReportService.getWeekStartMonday(any(LocalDate.class))).thenReturn(monday);

        // Act
        attendanceCronPM.sendWeeklyEmail();

        // Assert
        verify(weeklyReportService, times(1)).getWeekStartMonday(any(LocalDate.class));
    }

    @Test
    void sendWeeklyEmail_shouldCallControllerWithPreviousMondayAndCronSource() throws Exception {
        // Arrange
        LocalDate today = LocalDate.now();
        LocalDate currentMonday = LocalDate.of(2024, 1, 15); // a Monday
        LocalDate previousMonday = currentMonday.minusWeeks(1); // 2024-01-08

        when(weeklyReportService.getWeekStartMonday(any(LocalDate.class))).thenReturn(currentMonday);

        // Act
        attendanceCronPM.sendWeeklyEmail();

        // Assert
        verify(attendanceController, times(1))
                .sendWeeklyAttendanceEmailHtml(previousMonday.toString(), "Cron");
    }

    @Test
    void sendWeeklyEmail_shouldComputePreviousMondayCorrectly() throws Exception {
        // Arrange
        LocalDate currentMonday = LocalDate.of(2024, 3, 11); // Monday
        LocalDate expectedPreviousMonday = LocalDate.of(2024, 3, 4); // previous Monday

        when(weeklyReportService.getWeekStartMonday(any(LocalDate.class))).thenReturn(currentMonday);

        // Act
        attendanceCronPM.sendWeeklyEmail();

        // Assert
        verify(attendanceController).sendWeeklyAttendanceEmailHtml(
                eq(expectedPreviousMonday.toString()), eq("Cron")
        );
    }

    @Test
    void sendWeeklyEmail_shouldNotPropagateExceptionWhenWeeklyServiceThrows() throws Exception {
        // Arrange
        when(weeklyReportService.getWeekStartMonday(any(LocalDate.class)))
                .thenThrow(new RuntimeException