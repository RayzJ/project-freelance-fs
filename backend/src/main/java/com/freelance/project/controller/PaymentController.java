package com.freelance.project.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.freelance.project.dto.PaymentNotificationDto;
import com.freelance.project.dto.ProjectDto;
import com.freelance.project.entity.ProjectStatus;
import com.freelance.project.service.PaymentNotificationService;
import com.freelance.project.service.ProjectService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PaymentController {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    
    @Autowired
    private PaymentNotificationService paymentNotificationService;
    
    @Autowired
    private ProjectService projectService;
    
    /**
     * Mark project as completed and trigger payment notification
     */
    @PostMapping("/projects/{projectId}/complete")
    public ResponseEntity<String> completeProject(@PathVariable Long projectId) {
        logger.info("Completing project and triggering payment notification: {}", projectId);
        
        try {
            // Update project status to COMPLETED
            ProjectDto project = projectService.updateProjectStatus(projectId, ProjectStatus.COMPLETED);
            
            // Send payment notification
            boolean notificationSent = paymentNotificationService.sendToFinanceTeam(projectId);
            
            if (notificationSent) {
                return ResponseEntity.ok("Project completed and payment notification sent successfully");
            } else {
                return ResponseEntity.ok("Project completed but payment notification failed");
            }
        } catch (Exception e) {
            logger.error("Error completing project {}: {}", projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Get payment data for finance team (project, employees, bank details)
     */
    @GetMapping("/projects/{projectId}/payment-data")
    public ResponseEntity<PaymentNotificationDto> getPaymentData(@PathVariable Long projectId) {
        logger.debug("Fetching payment data for project: {}", projectId);
        
        try {
            PaymentNotificationDto paymentData = paymentNotificationService.getPaymentDataPreview(projectId);
            return ResponseEntity.ok(paymentData);
        } catch (Exception e) {
            logger.error("Error fetching payment data for project {}: {}", projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Manually trigger finance notification
     */
    @PostMapping("/projects/{projectId}/notify-finance")
    public ResponseEntity<String> notifyFinance(@PathVariable Long projectId) {
        logger.info("Manually triggering finance notification for project: {}", projectId);
        
        try {
            boolean success = paymentNotificationService.sendToFinanceTeam(projectId);
            
            if (success) {
                return ResponseEntity.ok("Payment notification sent successfully");
            } else {
                return ResponseEntity.badRequest().body("Failed to send payment notification");
            }
        } catch (Exception e) {
            logger.error("Error sending payment notification for project {}: {}", projectId, e.getMessage());
            throw e;
        }
    }
    
    /**
     * List completed projects ready for payment processing
     */
    @GetMapping("/projects/completed")
    public ResponseEntity<List<ProjectDto>> getCompletedProjects() {
        logger.debug("Fetching completed projects ready for payment");
        
        try {
            List<ProjectDto> completedProjects = projectService.getProjectsByStatus(ProjectStatus.COMPLETED);
            return ResponseEntity.ok(completedProjects);
        } catch (Exception e) {
            logger.error("Error fetching completed projects: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Send bulk payment notifications for multiple projects
     */
    @PostMapping("/projects/bulk-notify-finance")
    public ResponseEntity<String> bulkNotifyFinance(@RequestBody List<Long> projectIds) {
        logger.info("Sending bulk payment notifications for {} projects", projectIds.size());
        
        try {
            boolean success = paymentNotificationService.sendBulkPaymentNotifications(projectIds);
            
            if (success) {
                return ResponseEntity.ok("Bulk payment notifications sent successfully");
            } else {
                return ResponseEntity.badRequest().body("Failed to send bulk payment notifications");
            }
        } catch (Exception e) {
            logger.error("Error sending bulk payment notifications: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * Check finance service availability
     */
    @GetMapping("/finance/health")
    public ResponseEntity<String> checkFinanceServiceHealth() {
        logger.debug("Checking finance service health");
        
        try {
            boolean isAvailable = paymentNotificationService.isFinanceServiceAvailable();
            
            if (isAvailable) {
                return ResponseEntity.ok("Finance service is available");
            } else {
                return ResponseEntity.badRequest().body("Finance service is not available");
            }
        } catch (Exception e) {
            logger.error("Error checking finance service health: {}", e.getMessage());
            throw e;
        }
    }
}