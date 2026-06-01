# Test Plan: Migrated Java Spring Boot Attendance Project

---

## 1. Unit Test Inventory

### 1.1 `ProjectApplication`

| Class | Method | Assertions |
|---|---|---|
| `ProjectApplication` | `main()` | Application context loads without exceptions |
| `ProjectApplication` | Context | `@EnableScheduling` bean is registered; scheduling infrastructure is active |

```java
@SpringBootTest
class ProjectApplicationTest {
    @Autowired
    private ApplicationContext context;

    @Test
    void contextLoads() {
        assertNotNull(context);
    }

    @Test
    void schedulingIsEnabled() {
        assertNotNull(context.getBean(ScheduledAnnotationBeanPostProcessor.class));
    }
}
```

---

### 1.2 `AttendanceController`

| Method | Input | Assertions |
|---|---|---|
| `buildSummary(int, String)` | `(1, "Manual")` | Returns `"1 Employee (Manual)"` |
| `buildSummary(int, String)` | `(5, "Manual")` | Returns `"5 Employees (Manual)"` |
| `buildSummary(int, String)` | `(0, "Auto")` | Returns `"0 Employees"` (non-manual path) |
| `buildSummary(int, String)` | `(1, "MANUAL")` | Case-insensitive match; returns `"1 Employee (Manual)"` |
| `sendAttendanceEmailHtml()` | `null, null, null, "Cron"` | Returns `200 OK`; `EmailService.send()` called once |
| `sendAttendanceEmailHtml()` | Valid date range | Returns correct `AttendanceRecord` list in body |
| `sendAttendanceEmailHtml()` | Invalid date range | Returns `400 Bad Request` |

```java
@ExtendWith(MockitoExtension.class)
class AttendanceControllerTest {

    @InjectMocks
    private AttendanceController controller;

    @Mock private AttendanceService attendanceService;
    @Mock private SoapClient soapClient;
    @Mock private EmailService emailService;
    @Mock private WeeklyAttendanceReportService weeklyReportService;
    @Mock private AttendanceReportLogService reportLogService;

    @Test
    void buildSummary_singular_manual() throws Exception {
        Method m = AttendanceController.class
            .getDeclaredMethod("buildSummary", int.class, String.class);
        m.setAccessible(true);
        assertEquals("1 Employee (Manual)", m.invoke(controller, 1, "Manual"));
    }

    @Test
    void buildSummary_plural_manual() throws Exception {
        Method m = AttendanceController.class
            .getDeclaredMethod("buildSummary", int.class, String.class);
        m.setAccessible(true);
        assertEquals("5 Employees (Manual)", m.invoke(controller, 5, "Manual"));
    }
}
```

---

### 1.3 `AttendanceCronPM`

| Method | Scenario | Assertions |
|---|---|---|
| `sendDailyEmail()` | Happy path | `attendanceController.sendAttendanceEmailHtml()` called with `(null, null, null, "Cron")` |
| `sendDailyEmail()` | Controller throws exception | Exception is caught; no re-throw; error is logged |
| Cron expression | `"0 0 21 * * *"` | Parses to 21:00 daily (validated via `CronExpression.parse()`) |

```java
@ExtendWith(MockitoExtension.class)
class AttendanceCronPMTest {

    @Mock private WeeklyAttendanceReportService weeklyReportService;
    @Mock private AttendanceController attendanceController;
    @InjectMocks private AttendanceCronPM cron;

    @Test
    void sendDailyEmail_invokesController() {
        cron.sendDailyEmail();
        verify(attendanceController, times(1))
            .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    @Test
    void sendDailyEmail_doesNotThrowOnControllerException() {
        doThrow(new RuntimeException("SOAP failure"))
            .when(attendanceController)
            .sendAttendanceEmailHtml(any(), any(), any(), eq("Cron"));
        assertDoesNotThrow(() -> cron.sendDailyEmail());
    }

    @Test
    void cronExpression_isValid() {
        assertDoesNotThrow(() ->
            CronExpression.parse("0 0 21 * * *"));
    }
}
```

---

### 1.4 `SoapClient` & `SoapParser`

| Method | Input | Assertions |
|---|---|---|
| `SoapClient.sendRequest()` | Valid SOAP endpoint | Returns non-null `SOAPMessage` |
| `SoapClient.sendRequest()` | Unreachable endpoint | Throws or returns error-wrapped response |
| `SoapParser.parse()` | Valid `SOAPMessage` | Returns populated `AttendanceSoapData` list |
| `SoapParser.parse()` | Malformed XML | Throws `SOAPException` or returns empty list |
| `SoapParser.parse()` | Empty SOAP body | Returns empty `List<AttendanceSoapData>` |

---

### 1.5 `AttendanceService`

| Method | Scenario | Assertions |
|---|---|---|
| `getRecords(LocalDate, LocalDate)` | Valid range | Returns non-null, non-empty list |
| `getRecords(LocalDate, LocalDate)` | Start > End | Throws `IllegalArgumentException` |
| `saveRecord(AttendanceRecord)` | Valid record | Record persisted; returned ID is non-null |
| `saveRecord(AttendanceRecord)` | Null record | Throws `IllegalArgumentException