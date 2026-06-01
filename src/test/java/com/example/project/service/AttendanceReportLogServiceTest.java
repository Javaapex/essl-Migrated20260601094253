package com.example.project.service;

import com.example.project.model.AttendanceReportLog;
import com.example.project.repository.AttendanceReportLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendanceReportLogServiceTest {

    @Mock
    private AttendanceReportLogRepository repository;

    @InjectMocks
    private AttendanceReportLogService service;

    private AttendanceReportLog sampleLog;

    @BeforeEach
    void setUp() {
        sampleLog = new AttendanceReportLog();
    }

    @Test
    void save_shouldReturnSavedLog_whenValidLogProvided() {
        when(repository.save(sampleLog)).thenReturn(sampleLog);

        AttendanceReportLog result = service.save(sampleLog);

        assertNotNull(result);
        assertEquals(sampleLog, result);
        verify(repository, times(1)).save(sampleLog);
    }

    @Test
    void save_shouldDelegateToRepository_andReturnRepositoryResult() {
        AttendanceReportLog savedLog = new AttendanceReportLog();
        when(repository.save(any(AttendanceReportLog.class))).thenReturn(savedLog);

        AttendanceReportLog result = service.save(sampleLog);

        assertNotNull(result);
        assertEquals(savedLog, result);
        verify(repository).save(sampleLog);
    }

    @Test
    void save_shouldCallRepositorySaveExactlyOnce() {
        when(repository.save(sampleLog)).thenReturn(sampleLog);

        service.save(sampleLog);

        verify(repository, times(1)).save(sampleLog);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void save_shouldReturnNullWhenRepositoryReturnsNull() {
        when(repository.save(any(AttendanceReportLog.class))).thenReturn(null);

        AttendanceReportLog result = service.save(sampleLog);

        assertNull(result);
        verify(repository).save(sampleLog);
    }

    @Test
    void save_shouldPropagateExceptionFromRepository() {
        when(repository.save(any(AttendanceReportLog.class)))
                .thenThrow(new RuntimeException("Database error"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.save(sampleLog));

        assertEquals("Database error", exception.getMessage());
        verify(repository).save(sampleLog);
    }

    @Test
    void findAll_shouldReturnListOfLogs_whenLogsExist() {
        AttendanceReportLog log1 = new AttendanceReportLog();
        AttendanceReportLog log2 = new AttendanceReportLog();
        List<AttendanceReportLog> expectedLogs = Arrays.asList(log1, log2);
        when(repository.findAll()).thenReturn(expectedLogs);

        List<AttendanceReportLog> result = service.findAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedLogs, result);
        verify(repository, times(1)).findAll();
    }

    @Test
    void findAll_shouldReturnEmptyList_whenNoLogsExist() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<AttendanceReportLog> result = service.findAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    void findAll_shouldDelegateToRepository() {
        List<AttendanceReportLog> expectedLogs = Collections.singletonList(sampleLog);
        when(repository.findAll()).thenReturn(expectedLogs);

        List<AttendanceReportLog> result = service.findAll();

        assertEquals(expectedLogs, result);
        verify(repository).findAll();
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findAll_shouldPropagateExceptionFromRepository() {
        when(repository.findAll()).thenThrow(new RuntimeException("Database connection failed"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.findAll());

        assertEquals("Database connection failed", exception.getMessage());
        verify(repository).findAll();
    }

    @Test
    void findAll_shouldReturnExactRepositoryResult() {
        AttendanceReportLog log1 = new AttendanceReportLog();
        AttendanceReportLog log2 = new AttendanceReportLog();
        AttendanceReportLog log3 = new AttendanceReportLog();
        List<AttendanceReportLog> expectedLogs = Arrays.asList(log1, log2, log3);
        when(repository.findAll()).thenReturn(expectedLogs);

        List<AttendanceReportLog> result = service.findAll();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertSame(expectedLogs, result);
    }
}