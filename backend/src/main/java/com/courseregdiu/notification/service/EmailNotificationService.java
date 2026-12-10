package com.courseregdiu.notification.service;

import com.courseregdiu.registration.entity.RegistrationItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Transactional email notification service using Resend HTTP API with safe dev fallback.
 */
@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    @Value("${app.email.resend-api-key:}")
    private String resendApiKey;

    @Value("${app.email.from:DIU Course Registration <noreply@registration.diu.edu.bd>}")
    private String fromAddress;

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://api.resend.com")
            .build();

    public void sendRegistrationSubmitted(String toEmail, String studentName, String studentId, String semesterName, int courseCount) {
        String subject = "[DIU Registration] Application Submitted - " + semesterName;
        String html = "<div style='font-family:sans-serif;max-width:600px;margin:0 auto;padding:24px;'>"
                + "<h2>Daffodil International University — Course Registration</h2>"
                + "<p>Dear <strong>" + escape(studentName) + "</strong> (ID: " + escape(studentId) + "),</p>"
                + "<p>Your course registration application for <strong>" + escape(semesterName) + "</strong> with <strong>"
                + courseCount + "</strong> course(s) has been submitted and forwarded to your academic advisor.</p>"
                + "</div>";
        String text = "Daffodil International University - Course Registration\n\n"
                + "Dear " + safe(studentName) + " (ID: " + safe(studentId) + "),\n"
                + "Your course registration application for " + safe(semesterName) + " with " + courseCount
                + " course(s) has been submitted and forwarded to your academic advisor.";
        dispatch(toEmail, subject, html, text);
    }

    public void sendAdvisorDecision(String toEmail, String studentName, String semesterName, String decision, String notes) {
        sendAdvisorDecision(toEmail, studentName, null, null, semesterName, decision, notes, List.of());
    }

    public void sendAdvisorDecision(
            String toEmail,
            String studentName,
            String studentId,
            String advisorName,
            String semesterName,
            String decision,
            String notes,
            List<RegistrationItem> items
    ) {
        String upperDecision = decision != null ? decision.toUpperCase() : "UPDATED";
        String subject = "[DIU Registration] Application " + upperDecision + " - " + semesterName;

        StringBuilder rowsHtml = new StringBuilder();
        StringBuilder rowsText = new StringBuilder();
        BigDecimal totalCredits = BigDecimal.ZERO;

        if (items != null && !items.isEmpty()) {
            for (RegistrationItem item : items) {
                String code = item.getCourse() != null ? item.getCourse().getCode() : "";
                String title = item.getCourse() != null ? item.getCourse().getTitle() : "";
                BigDecimal credits = item.getCourse() != null && item.getCourse().getCredits() != null
                        ? item.getCourse().getCredits() : BigDecimal.ZERO;
                totalCredits = totalCredits.add(credits);
                String section = item.getSection() != null ? item.getSection().getSectionName() : "TBA";
                String type = item.getCourseType() != null ? item.getCourseType().getDbValue() : "general";

                rowsHtml.append("<tr>")
                        .append("<td style='padding:8px;border-bottom:1px solid #e2e8f0;'>").append(escape(code)).append("</td>")
                        .append("<td style='padding:8px;border-bottom:1px solid #e2e8f0;'>").append(escape(title)).append("</td>")
                        .append("<td style='padding:8px;border-bottom:1px solid #e2e8f0;'>").append(escape(section)).append("</td>")
                        .append("<td style='padding:8px;border-bottom:1px solid #e2e8f0;'>").append(escape(type)).append("</td>")
                        .append("<td style='padding:8px;border-bottom:1px solid #e2e8f0;'>").append(credits).append("</td>")
                        .append("</tr>");
                rowsText.append(" - ").append(code).append(" | ").append(title)
                        .append(" | Section: ").append(section)
                        .append(" | Type: ").append(type)
                        .append(" | Credits: ").append(credits).append("\n");
            }
        }

        String tableHtml = items != null && !items.isEmpty()
                ? "<table style='width:100%;border-collapse:collapse;margin-top:16px;font-size:13px;'>"
                + "<thead><tr style='background:#f8fafc;text-align:left;'>"
                + "<th style='padding:8px;border-bottom:2px solid #cbd5e1;'>Code</th>"
                + "<th style='padding:8px;border-bottom:2px solid #cbd5e1;'>Title</th>"
                + "<th style='padding:8px;border-bottom:2px solid #cbd5e1;'>Section</th>"
                + "<th style='padding:8px;border-bottom:2px solid #cbd5e1;'>Type</th>"
                + "<th style='padding:8px;border-bottom:2px solid #cbd5e1;'>Credits</th>"
                + "</tr></thead><tbody>" + rowsHtml + "</tbody></table>"
                + "<p style='margin-top:12px;'><strong>Total Credits:</strong> " + totalCredits + "</p>"
                : "";

        String html = "<div style='font-family:sans-serif;max-width:640px;margin:0 auto;padding:24px;'>"
                + "<h2>Daffodil International University — Advising Decision</h2>"
                + "<p>Dear <strong>" + escape(studentName) + "</strong>"
                + (studentId != null && !studentId.isBlank() ? " (ID: " + escape(studentId) + ")" : "") + ",</p>"
                + "<p>Your registration application for <strong>" + escape(semesterName) + "</strong> has been <strong>"
                + escape(upperDecision) + "</strong>"
                + (advisorName != null && !advisorName.isBlank() ? " by <strong>" + escape(advisorName) + "</strong>" : "")
                + ".</p>"
                + (notes != null && !notes.isBlank() ? "<p><strong>Advisor Remarks:</strong> " + escape(notes) + "</p>" : "")
                + tableHtml
                + "</div>";

        String text = "Daffodil International University - Advising Decision\n\n"
                + "Dear " + safe(studentName) + (studentId != null && !studentId.isBlank() ? " (ID: " + studentId + ")" : "") + ",\n"
                + "Your registration application for " + safe(semesterName) + " has been " + upperDecision
                + (advisorName != null && !advisorName.isBlank() ? " by " + advisorName : "") + ".\n"
                + (notes != null && !notes.isBlank() ? "Advisor Remarks: " + notes + "\n" : "")
                + (!rowsText.isEmpty() ? "\nCourses:\n" + rowsText + "Total Credits: " + totalCredits + "\n" : "");

        dispatch(toEmail, subject, html, text);
    }

    private void dispatch(String toEmail, String subject, String html, String text) {
        if (toEmail == null || toEmail.isBlank()) {
            return;
        }
        if (resendApiKey == null || resendApiKey.isBlank() || resendApiKey.contains("placeholder")) {
            log.info("[Email Mock] Simulated dispatch to={} subject={}", toEmail, subject);
            return;
        }
        try {
            restClient.post()
                    .uri("/emails")
                    .header("Authorization", "Bearer " + resendApiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "from", fromAddress,
                            "to", List.of(toEmail),
                            "subject", subject,
                            "html", html,
                            "text", text
                    ))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            log.warn("[Email] Resend dispatch failed for {}: {}", toEmail, ex.getMessage());
        }
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
