package com.northwest.seamless.service.implementations;

import java.util.List;
import java.util.Map;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.northwest.seamless.configurations.GraphAuthService;
import com.northwest.seamless.entity.appraisal.AppraisalCycle;
import com.northwest.seamless.entity.hris.EmployeeEntity;
import com.northwest.seamless.utils.Utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class GraphMailService {

        private final GraphAuthService authService;
        private final Utils utils;

        private final WebClient webClient = WebClient.builder()
                        .baseUrl("https://graph.microsoft.com/v1.0")
                        .build();

        public void sendMail(String to, String subject, String body) {

                try {
                        String token = authService.getAccessToken();

                        String sender = "noreply@northwestpetroleum-ng.com";

                        Map<String, Object> email = Map.of(
                                        "message", Map.of(
                                                        "subject", subject,
                                                        "body", Map.of(
                                                                        "contentType", "HTML",
                                                                        "content", body),
                                                        "toRecipients", List.of(
                                                                        Map.of(
                                                                                        "emailAddress", Map.of(
                                                                                                        "address",
                                                                                                        to)))),
                                        "saveToSentItems", true);

                        webClient.post()
                                        .uri("/users/{sender}/sendMail", sender)
                                        .header("Authorization", "Bearer " + token)
                                        .bodyValue(email)
                                        .retrieve()
                                        .toBodilessEntity()
                                        .doOnSuccess(response -> log.info("Mail sent successfully to {}", to))
                                        .doOnError(error -> log.error("Error sending mail to {}", to, error))
                                        .subscribe();

                } catch (WebClientResponseException e) {
                        log.error("Graph API error sending mail to {}. Status: {}, Body: {}",
                                        to, e.getStatusCode(), e.getResponseBodyAsString(), e);

                } catch (WebClientRequestException e) {
                        log.error("Network error sending mail to {}", to, e);

                } catch (Exception e) {
                        log.error("Unexpected error sending mail to {}", to, e);
                }
        }

        @Async("emailExecutor")
        public void sendEmailAsync(List<EmployeeEntity> employees,
                        AppraisalCycle cycle) {

                for (EmployeeEntity emp : employees) {

                        if ("E-001".equals(emp.getStaffId())) {
                                continue;
                        }

                        // if (emp.getWorkEmail() == null || emp.getWorkEmail().isBlank()) {
                        // log.warn("Skipping appraisal email: no work email for staff {}",
                        // emp.getStaffId());
                        // continue;
                        // }

                        sendMail(
                                        emp.getWorkEmail(),
                                        "Annual Appraisal Notification",
                                        utils.buildAppraisalNotificationEmail(
                                                        emp.getFirstName() + " " + emp.getLastName(),
                                                        cycle.getAppraisalYear(),
                                                        String.valueOf(cycle.getStartDate()),
                                                        String.valueOf(cycle.getEndDate())));
                }
        }

        @Async("emailExecutor")
        public void sendObjectiveReminderAsync(List<EmployeeEntity> employees,
                        AppraisalCycle cycle) {

                for (EmployeeEntity emp : employees) {

                        if ("E-001".equals(emp.getStaffId())) {
                                continue;
                        }

                        sendMail(
                                        emp.getWorkEmail(),
                                        "Reminder: Complete and Submit Your Performance Objectives",
                                        utils.buildObjectiveReminderEmail(
                                                        emp.getFirstName() + " " + emp.getLastName(),
                                                        cycle.getAppraisalYear(),
                                                        String.valueOf(cycle.getSubmissionDeadLine())));
                }
        }

        @Async("emailExecutor")
        public void sendSelfAppraisalReminderAsync(List<EmployeeEntity> employees,
                        AppraisalCycle cycle) {

                for (EmployeeEntity emp : employees) {

                        if ("E-001".equals(emp.getStaffId())) {
                                continue;
                        }

                        sendMail(
                                        emp.getWorkEmail(),
                                        "Action Required: Complete Your Self-Appraisal Before the Deadline",
                                        utils.buildSelfAppraisalReminderEmail(
                                                        emp.getFirstName() + " " + emp.getLastName(),
                                                        cycle.getAppraisalYear(),
                                                        String.valueOf(cycle.getSelfAppraisalDeadLine())));
                }
        }

        @Async("emailExecutor")
        public void sendReminderToSupervisorsAsync(List<EmployeeEntity> employees,
                        AppraisalCycle cycle) {

                for (EmployeeEntity emp : employees) {

                        if ("E-001".equals(emp.getStaffId())) {
                                continue;
                        }

                        sendMail(
                                        emp.getWorkEmail(),
                                        "Action Required: Complete Pending Staff Appraisals Before the Deadline",
                                        utils.buildReminderEmailToSupervisors(
                                                        emp.getFirstName() + " " + emp.getLastName(),
                                                        cycle.getAppraisalYear(), String.valueOf(cycle.getEndDate())));
                }
        }
}