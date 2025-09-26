package com.example.admin.modules.mail.service;

import com.example.admin.modules.form.entity.ContactSubmission;
import com.example.admin.modules.mail.entity.MailRoute;
import com.example.admin.modules.mail.repo.MailRouteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class MailNotificationService {
    private static final Logger log = LoggerFactory.getLogger(MailNotificationService.class);

    private final JavaMailSender mailSender;
    private final MailRouteRepository mailRouteRepository;
    private final boolean notificationsEnabled;
    private final String overrideFrom;

    public MailNotificationService(JavaMailSender mailSender,
                                   MailRouteRepository mailRouteRepository,
                                   @Value("${mail.notifications.enabled:true}") boolean notificationsEnabled,
                                   @Value("${mail.notifications.from:}") String overrideFrom) {
        this.mailSender = mailSender;
        this.mailRouteRepository = mailRouteRepository;
        this.notificationsEnabled = notificationsEnabled;
        this.overrideFrom = overrideFrom;
    }

    public void sendContactSubmission(ContactSubmission submission) {
        if (!notificationsEnabled) {
            log.debug("Mail notifications disabled, skip contact submission mail for id={}", submission.getId());
            return;
        }

        RecipientBundle recipients = resolveRecipients(submission.getRegion());
        if (recipients.to.isEmpty()) {
            log.warn("No recipients resolved for region='{}'; contact submission id={} will not trigger email", submission.getRegion(), submission.getId());
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());

            helper.setTo(recipients.to.toArray(new String[0]));
            if (!recipients.cc.isEmpty()) {
                helper.setCc(recipients.cc.toArray(new String[0]));
            }
            if (!recipients.bcc.isEmpty()) {
                helper.setBcc(recipients.bcc.toArray(new String[0]));
            }

            String fromAddress = resolveFromAddress();
            if (StringUtils.hasText(fromAddress)) {
                helper.setFrom(fromAddress);
            }

            helper.setSubject(buildSubject(submission));
            helper.setText(buildBody(submission, recipients.regionUsed), true);

            mailSender.send(message);
            log.info("Contact submission id={} email dispatched to {}", submission.getId(), recipients.to);
        } catch (MessagingException | MailException ex) {
            log.error("Failed to send contact submission email for id={}: {}", submission.getId(), ex.getMessage(), ex);
        }
    }

    private String resolveFromAddress() {
        if (StringUtils.hasText(overrideFrom)) {
            return overrideFrom.trim();
        }
        if (mailSender instanceof org.springframework.mail.javamail.JavaMailSenderImpl) {
            String username = ((org.springframework.mail.javamail.JavaMailSenderImpl) mailSender).getUsername();
            if (StringUtils.hasText(username)) {
                return username;
            }
        }
        return null;
    }

    private String buildSubject(ContactSubmission submission) {
        String subject = submission.getSubject();
        if (!StringUtils.hasText(subject)) {
            subject = "新的联系表单提交";
        }
        return String.format("[Contact] %s - %s", submission.getName(), subject.trim());
    }

    private String buildBody(ContactSubmission submission, String resolvedRegion) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body>");
        sb.append("<h2>新的联系表单提交</h2>");
        sb.append("<table style=\"border-collapse:collapse;\" border=\"1\" cellpadding=\"6\">");
        appendRow(sb, "提交时间", submission.getCreated_at() != null ? submission.getCreated_at().toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "-");
        appendRow(sb, "姓名", submission.getName());
        appendRow(sb, "邮箱", submission.getEmail());
        appendRow(sb, "电话", valueOrDash(submission.getPhone()));
        appendRow(sb, "公司", valueOrDash(submission.getCompany()));
        appendRow(sb, "主题", valueOrDash(submission.getSubject()));
        appendRow(sb, "地区", valueOrDash(submission.getRegion()));
        appendRow(sb, "语言", valueOrDash(submission.getLang()));
        appendRow(sb, "路由匹配", valueOrDash(resolvedRegion));
        appendRow(sb, "来源", valueOrDash(submission.getSource()));
        appendRow(sb, "Landing Page", valueOrDash(submission.getLanding_page()));
        appendRow(sb, "Referrer", valueOrDash(submission.getReferrer()));
        appendRow(sb, "用户代理", valueOrDash(submission.getUser_agent()));
        sb.append("</table>");

        sb.append("<h3>留言内容</h3>");
        sb.append("<pre style=\"white-space: pre-wrap; background: #f7f7f7; padding: 12px; border-radius: 4px;\">");
        sb.append(escapeHtml(submission.getMessage()))
                .append("</pre>");
        sb.append("</body></html>");
        return sb.toString();
    }

    private void appendRow(StringBuilder sb, String label, String value) {
        sb.append("<tr><th style=\"text-align:left;background:#f0f0f0;\">")
                .append(escapeHtml(label))
                .append("</th><td>")
                .append(escapeHtml(value))
                .append("</td></tr>");
    }

    private String valueOrDash(String value) {
        return StringUtils.hasText(value) ? value : "-";
    }

    private String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private RecipientBundle resolveRecipients(String region) {
        String key = StringUtils.hasText(region) ? region.trim() : "";
        List<MailRoute> routes = key.isEmpty()
                ? Collections.emptyList()
                : mailRouteRepository.findAllByRegionIgnoreCaseAndIsActive(key, true, org.springframework.data.domain.Sort.by("id").ascending());
        if (routes.isEmpty()) {
            routes = mailRouteRepository.findAllByRegionIgnoreCaseAndIsActive("default", true, org.springframework.data.domain.Sort.by("id").ascending());
            if (CollectionUtils.isEmpty(routes)) {
                return new RecipientBundle(key, new LinkedHashSet<>(), new LinkedHashSet<>(), new LinkedHashSet<>());
            }
            return buildBundle("default", routes);
        }
        return buildBundle(key, routes);
    }

    private RecipientBundle buildBundle(String regionUsed, List<MailRoute> routes) {
        LinkedHashSet<String> to = new LinkedHashSet<>();
        LinkedHashSet<String> cc = new LinkedHashSet<>();
        LinkedHashSet<String> bcc = new LinkedHashSet<>();
        for (MailRoute route : routes) {
            addAll(to, route.getToEmails());
            addAll(cc, route.getCcEmails());
            addAll(bcc, route.getBccEmails());
        }
        return new RecipientBundle(regionUsed, to, cc, bcc);
    }

    private void addAll(Set<String> bucket, String raw) {
        if (!StringUtils.hasText(raw)) {
            return;
        }
        Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .forEach(bucket::add);
    }

    private static class RecipientBundle {
        private final String regionUsed;
        private final LinkedHashSet<String> to;
        private final LinkedHashSet<String> cc;
        private final LinkedHashSet<String> bcc;

        private RecipientBundle(String regionUsed, LinkedHashSet<String> to, LinkedHashSet<String> cc, LinkedHashSet<String> bcc) {
            this.regionUsed = regionUsed;
            this.to = to;
            this.cc = cc;
            this.bcc = bcc;
        }
    }
}
