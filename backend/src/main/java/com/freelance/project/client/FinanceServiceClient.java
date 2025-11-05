package com.freelance.project.client;

import com.freelance.project.dto.PaymentNotificationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class FinanceServiceClient {
    
    private static final Logger logger = LoggerFactory.getLogger(FinanceServiceClient.class);
    
    private final WebClient financeWebClient;
    
    public FinanceServiceClient(@Qualifier("financeWebClient") WebClient financeWebClient) {
        this.financeWebClient = financeWebClient;
    }
    
    /**
     * Send payment notification to finance team
     */
    public boolean sendPaymentNotification(PaymentNotificationDto paymentData) {
        try {
            logger.info("Sending payment notification for project: {}", paymentData.getProjectId());
            
            String response = financeWebClient
                    .post()
                    .uri("/api/finance/payment-notifications")
                    .bodyValue(paymentData)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
                    
            logger.info("Payment notification sent successfully for project: {}", paymentData.getProjectId());
            return true;
            
        } catch (WebClientResponseException e) {
            logger.error("Error sending payment notification for project {}: {} - {}", 
                    paymentData.getProjectId(), e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to send payment notification: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error sending payment notification for project {}: {}", 
                    paymentData.getProjectId(), e.getMessage());
            throw new RuntimeException("Failed to send payment notification", e);
        }
    }
    
    /**
     * Check finance service health
     */
    public boolean isFinanceServiceAvailable() {
        try {
            logger.debug("Checking finance service availability");
            
            String response = financeWebClient
                    .get()
                    .uri("/api/finance/health")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
                    
            return "OK".equals(response);
            
        } catch (Exception e) {
            logger.warn("Finance service is not available: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Send bulk payment notifications
     */
    public boolean sendBulkPaymentNotifications(java.util.List<PaymentNotificationDto> paymentDataList) {
        try {
            logger.info("Sending bulk payment notifications for {} projects", paymentDataList.size());
            
            String response = financeWebClient
                    .post()
                    .uri("/api/finance/payment-notifications/bulk")
                    .bodyValue(paymentDataList)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
                    
            logger.info("Bulk payment notifications sent successfully for {} projects", paymentDataList.size());
            return true;
            
        } catch (WebClientResponseException e) {
            logger.error("Error sending bulk payment notifications: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to send bulk payment notifications: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error sending bulk payment notifications: {}", e.getMessage());
            throw new RuntimeException("Failed to send bulk payment notifications", e);
        }
    }
}