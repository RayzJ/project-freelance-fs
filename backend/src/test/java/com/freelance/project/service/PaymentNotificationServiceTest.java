package com.freelance.project.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.freelance.project.client.CompanyServiceClient;
import com.freelance.project.client.EmployeeServiceClient;
import com.freelance.project.client.FinanceServiceClient;
import com.freelance.project.dto.CompanyDto;
import com.freelance.project.dto.EmployeeDto;
import com.freelance.project.dto.PaymentNotificationDto;
import com.freelance.project.entity.Project;
import com.freelance.project.entity.ProjectEmployee;
import com.freelance.project.entity.ProjectEmployeeStatus;
import com.freelance.project.repository.ProjectEmployeeRepository;
import com.freelance.project.repository.ProjectRepository;

@ExtendWith(MockitoExtension.class)
class PaymentNotificationServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectEmployeeRepository projectEmployeeRepository;

    @Mock
    private EmployeeServiceClient employeeServiceClient;

    @Mock
    private CompanyServiceClient companyServiceClient;

    @Mock
    private FinanceServiceClient financeServiceClient;

    @InjectMocks
    private PaymentNotificationService paymentNotificationService;

    private Project testProject;
    private ProjectEmployee testProjectEmployee;
    private CompanyDto clientCompany;
    private CompanyDto vendorCompany;
    private EmployeeDto employee;

    @BeforeEach
    void setUp() {
        testProject = new Project(
            1L, 2L, "Test Project", "Test Description",
            Arrays.asList(1L, 2L), 5, new BigDecimal("50000.00"),
            30, LocalDate.now().minusDays(30), LocalDate.now(),
            "test-attachment.pdf"
        );
        testProject.setProjectId(1L);

        testProjectEmployee = new ProjectEmployee();
        testProjectEmployee.setEmployeeId(100L);
        testProjectEmployee.setStatus(ProjectEmployeeStatus.WORKING);
        testProjectEmployee.setWorkingDays(20);
        testProjectEmployee.setWorkedStartDate(LocalDate.now().minusDays(20));
        testProjectEmployee.setWorkedEndDate(LocalDate.now());

        clientCompany = new CompanyDto();
        clientCompany.setId(1L);
        clientCompany.setName("Client Company");
        clientCompany.setBankName("Client Bank");
        clientCompany.setAccountNumber("111111111");
        clientCompany.setIfsc("CLNT0001");
        clientCompany.setAccountHolder("Client Company");

        vendorCompany = new CompanyDto();
        vendorCompany.setId(2L);
        vendorCompany.setName("Vendor Company");
        vendorCompany.setPointOfContact("vendor@company.com");
        vendorCompany.setBankName("Test Bank");
        vendorCompany.setAccountNumber("123456789");
        vendorCompany.setIfsc("TEST0001");
        vendorCompany.setAccountHolder("Vendor Company");

        employee = new EmployeeDto();
        employee.setEmployeeId(100L);
        employee.setFirstName("John");
        employee.setLastName("Doe");
        employee.setEmail("john.doe@email.com");
        employee.setSalary(new BigDecimal("50000.00"));
        employee.setBankName("Employee Bank");
        employee.setBankAccountNumber("999999999");
        employee.setIfscCode("EMP0001");
        employee.setPanNumber("ABCDE1234F");
    }

    @Test
    void preparePaymentData_Success() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(companyServiceClient.getCompanyById(1L)).thenReturn(clientCompany);
        when(companyServiceClient.getCompanyById(2L)).thenReturn(vendorCompany);
        when(projectEmployeeRepository.findByProjectProjectIdAndStatus(1L, ProjectEmployeeStatus.WORKING))
            .thenReturn(Arrays.asList(testProjectEmployee));
        when(employeeServiceClient.getEmployeeById(100L)).thenReturn(employee);

        PaymentNotificationDto result = paymentNotificationService.preparePaymentData(1L);

        assertNotNull(result);
        assertEquals(1L, result.getProjectId());
        assertEquals("Test Project", result.getProjectTitle());
        assertEquals("Client Company", result.getClientCompanyName());
        assertEquals("Vendor Company", result.getVendorCompanyName());
        assertEquals("Test Bank", result.getVendorBankName());
        assertEquals(1, result.getEmployeePayments().size());

        verify(projectRepository).findById(1L);
        verify(companyServiceClient).getCompanyById(1L);
        verify(companyServiceClient).getCompanyById(2L);
        verify(projectEmployeeRepository).findByProjectProjectIdAndStatus(1L, ProjectEmployeeStatus.WORKING);
        verify(employeeServiceClient).getEmployeeById(100L);
    }

    @Test
    void preparePaymentData_ProjectNotFound_ThrowsException() {
        when(projectRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> paymentNotificationService.preparePaymentData(1L));
        assertEquals("Project not found: 1", exception.getMessage());

        verify(projectRepository).findById(1L);
        verifyNoInteractions(companyServiceClient, projectEmployeeRepository, employeeServiceClient);
    }

    @Test
    void sendToFinanceTeam_Success() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(companyServiceClient.getCompanyById(1L)).thenReturn(clientCompany);
        when(companyServiceClient.getCompanyById(2L)).thenReturn(vendorCompany);
        when(projectEmployeeRepository.findByProjectProjectIdAndStatus(1L, ProjectEmployeeStatus.WORKING))
            .thenReturn(Arrays.asList(testProjectEmployee));
        when(employeeServiceClient.getEmployeeById(100L)).thenReturn(employee);
        when(financeServiceClient.sendPaymentNotification(any(PaymentNotificationDto.class))).thenReturn(true);

        boolean result = paymentNotificationService.sendToFinanceTeam(1L);

        assertTrue(result);
        verify(financeServiceClient).sendPaymentNotification(any(PaymentNotificationDto.class));
    }

    @Test
    void sendToFinanceTeam_FinanceServiceFails_ReturnsFalse() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(companyServiceClient.getCompanyById(1L)).thenReturn(clientCompany);
        when(companyServiceClient.getCompanyById(2L)).thenReturn(vendorCompany);
        when(projectEmployeeRepository.findByProjectProjectIdAndStatus(1L, ProjectEmployeeStatus.WORKING))
            .thenReturn(Arrays.asList(testProjectEmployee));
        when(employeeServiceClient.getEmployeeById(100L)).thenReturn(employee);
        when(financeServiceClient.sendPaymentNotification(any(PaymentNotificationDto.class))).thenReturn(false);

        boolean result = paymentNotificationService.sendToFinanceTeam(1L);

        assertFalse(result);
        verify(financeServiceClient).sendPaymentNotification(any(PaymentNotificationDto.class));
    }

    @Test
    void sendBulkPaymentNotifications_Success() {
        List<Long> projectIds = Arrays.asList(1L, 2L);
        
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(projectRepository.findById(2L)).thenReturn(Optional.of(testProject));
        when(companyServiceClient.getCompanyById(1L)).thenReturn(clientCompany);
        when(companyServiceClient.getCompanyById(2L)).thenReturn(vendorCompany);
        when(projectEmployeeRepository.findByProjectProjectIdAndStatus(anyLong(), eq(ProjectEmployeeStatus.WORKING)))
            .thenReturn(Arrays.asList(testProjectEmployee));
        when(employeeServiceClient.getEmployeeById(100L)).thenReturn(employee);
        when(financeServiceClient.sendBulkPaymentNotifications(anyList())).thenReturn(true);

        boolean result = paymentNotificationService.sendBulkPaymentNotifications(projectIds);

        assertTrue(result);
        verify(financeServiceClient).sendBulkPaymentNotifications(anyList());
    }

    @Test
    void sendBulkPaymentNotifications_NoValidData_ReturnsFalse() {
        List<Long> projectIds = Arrays.asList(1L);
        
        when(projectRepository.findById(1L)).thenReturn(Optional.empty());

        boolean result = paymentNotificationService.sendBulkPaymentNotifications(projectIds);

        assertFalse(result);
        verify(financeServiceClient, never()).sendBulkPaymentNotifications(anyList());
    }

    @Test
    void isFinanceServiceAvailable_Success() {
        when(financeServiceClient.isFinanceServiceAvailable()).thenReturn(true);

        boolean result = paymentNotificationService.isFinanceServiceAvailable();

        assertTrue(result);
        verify(financeServiceClient).isFinanceServiceAvailable();
    }

    @Test
    void getPaymentDataPreview_Success() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(companyServiceClient.getCompanyById(1L)).thenReturn(clientCompany);
        when(companyServiceClient.getCompanyById(2L)).thenReturn(vendorCompany);
        when(projectEmployeeRepository.findByProjectProjectIdAndStatus(1L, ProjectEmployeeStatus.WORKING))
            .thenReturn(Arrays.asList(testProjectEmployee));
        when(employeeServiceClient.getEmployeeById(100L)).thenReturn(employee);

        PaymentNotificationDto result = paymentNotificationService.getPaymentDataPreview(1L);

        assertNotNull(result);
        assertEquals(1L, result.getProjectId());
        assertEquals("Test Project", result.getProjectTitle());
    }
}