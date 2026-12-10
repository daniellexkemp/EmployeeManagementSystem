package com.employeemanagement;

import com.employeemanagement.config.SecurityConfig;
import com.employeemanagement.controller.TimeOffController;
import com.employeemanagement.model.AuditAction;
import com.employeemanagement.model.CurrentUser;
import com.employeemanagement.model.Employee;
import com.employeemanagement.model.TimeOffRequest;
import com.employeemanagement.model.Users;
import com.employeemanagement.repository.EmployeeRepository;
import com.employeemanagement.repository.TimeOffRepository;
import com.employeemanagement.repository.UserRepository;
import com.employeemanagement.service.AuditService;
import com.employeemanagement.service.AuthService;
import com.employeemanagement.service.TimeOffService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TimeOffController.class)
@Import({SecurityConfig.class, TimeOffService.class})
@EnableWebSecurity
class TimeOffSubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TimeOffRepository timeOffRepository;

    @MockitoBean
    private EmployeeRepository employeeRepository;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private AuditService auditService;

    @MockitoBean
    private UserRepository userRepository;

    private Employee employee;

    @BeforeEach
    void setUp() {

        Users user = new Users();
        user.setUsername("employee");
        user.setRole("EMPLOYEE");
        user.setEnabled(true);

        when(userRepository.findByUsername("employee"))
                .thenReturn(Optional.of(user));

        CurrentUser currentUser = new CurrentUser(
                1L,
                1L,
                "employee",
                "EMPLOYEE",
                "Alex",
                "Employee",
                "alex@example.com",
                "IT",
                "Employee"
        );

        when(authService.getCurrentUser("employee"))
                .thenReturn(currentUser);

        employee = new Employee();
        employee.setId(1L);
        employee.setFirstName("Alex");
        employee.setLastName("Employee");
    }

    // Unsupported leave types must be rejected by the backend.

    @Test
    void unsupportedLeaveTypeReturnsBadRequest() throws Exception {

        String request = """
                {
                    "leaveType": "INVALID",
                    "startDate": "2027-02-15",
                    "endDate": "2027-02-16",
                    "reason": "Validation testing"
                }
                """;

        mockMvc.perform(post("/api/timeoff")
                .with(user("employee").authorities(
                        new SimpleGrantedAuthority("EMPLOYEE")))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(
                        "Invalid leave type. Allowed values are VACATION, SICK, and PERSONAL."));

        verifyNoInteractions(timeOffRepository);
        verifyNoInteractions(auditService);
    }

    // A missing leave type must be rejected.

    @Test
    void missingLeaveTypeReturnsBadRequest() throws Exception {

        String request = """
                {
                    "startDate": "2027-02-15",
                    "endDate": "2027-02-16",
                    "reason": "Validation testing"
                }
                """;

        mockMvc.perform(post("/api/timeoff")
                .with(user("employee").authorities(
                        new SimpleGrantedAuthority("EMPLOYEE")))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(
                        "Leave type is required."));

        verifyNoInteractions(timeOffRepository);
        verifyNoInteractions(auditService);
    }

    // A missing start date must be rejected.

    @Test
    void missingStartDateReturnsBadRequest() throws Exception {

        String request = """
                {
                    "leaveType": "VACATION",
                    "endDate": "2027-02-16",
                    "reason": "Validation testing"
                }
                """;

        mockMvc.perform(post("/api/timeoff")
                .with(user("employee").authorities(
                        new SimpleGrantedAuthority("EMPLOYEE")))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(
                        "Start date and end date are required."));

        verifyNoInteractions(timeOffRepository);
        verifyNoInteractions(auditService);
    }

    // A missing end date must be rejected.

    @Test
    void missingEndDateReturnsBadRequest() throws Exception {

        String request = """
                {
                    "leaveType": "VACATION",
                    "startDate": "2027-02-15",
                    "reason": "Validation testing"
                }
                """;

        mockMvc.perform(post("/api/timeoff")
                .with(user("employee").authorities(
                        new SimpleGrantedAuthority("EMPLOYEE")))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(
                        "Start date and end date are required."));

        verifyNoInteractions(timeOffRepository);
        verifyNoInteractions(auditService);
    }

    // An end date before the start date must be rejected.

    @Test
    void invalidDateRangeReturnsBadRequest() throws Exception {

        String request = """
                {
                    "leaveType": "VACATION",
                    "startDate": "2027-02-16",
                    "endDate": "2027-02-15",
                    "reason": "Validation testing"
                }
                """;

        mockMvc.perform(post("/api/timeoff")
                .with(user("employee").authorities(
                        new SimpleGrantedAuthority("EMPLOYEE")))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(
                        "End date cannot be before start date."));

        verifyNoInteractions(timeOffRepository);
        verifyNoInteractions(auditService);
    }

    // A valid submission must return HTTP 201.

    @Test
    void validSubmissionReturnsCreated() throws Exception {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(timeOffRepository.save(any(TimeOffRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        String request = """
                {
                    "leaveType": "VACATION",
                    "startDate": "2027-02-15",
                    "endDate": "2027-02-16",
                    "reason": "Assignment 11 testing"
                }
                """;

        mockMvc.perform(post("/api/timeoff")
                .with(user("employee").authorities(
                        new SimpleGrantedAuthority("EMPLOYEE")))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId").value(1))
                .andExpect(jsonPath("$.employeeName").value(
                        "Alex Employee"))
                .andExpect(jsonPath("$.leaveType").value("VACATION"))
                .andExpect(jsonPath("$.daysRequested").value(2))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(timeOffRepository).save(any(TimeOffRequest.class));

        verify(auditService).record(
                eq(AuditAction.SUBMIT_TIMEOFF),
                anyString(),
                anyString()
        );
    }

    // Leave type normalization must also work through the API.

    @Test
    void mixedCaseLeaveTypeIsNormalized() throws Exception {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(timeOffRepository.save(any(TimeOffRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        String request = """
                {
                    "leaveType": "  Sick  ",
                    "startDate": "2027-02-15",
                    "endDate": "2027-02-15",
                    "reason": "Normalization testing"
                }
                """;

        mockMvc.perform(post("/api/timeoff")
                .with(user("employee").authorities(
                        new SimpleGrantedAuthority("EMPLOYEE")))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.leaveType").value("SICK"))
                .andExpect(jsonPath("$.daysRequested").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(timeOffRepository).save(any(TimeOffRequest.class));
    }

    // Unauthenticated users cannot submit time-off requests.

    @Test
    void unauthenticatedSubmissionReturnsUnauthorized() throws Exception {

        String request = """
                {
                    "leaveType": "VACATION",
                    "startDate": "2027-02-15",
                    "endDate": "2027-02-16",
                    "reason": "Authorization testing"
                }
                """;

        mockMvc.perform(post("/api/timeoff")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(timeOffRepository);
        verifyNoInteractions(auditService);
    }

    // Employees cannot retrieve another employee's requests.

    @Test
    void employeeCannotAccessAnotherEmployeesRequests() throws Exception {

        mockMvc.perform(get("/api/timeoff/employee/2")
                .with(user("employee").authorities(
                        new SimpleGrantedAuthority("EMPLOYEE"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(timeOffRepository);
    }
}