package com.snowCool.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.snowCool.dto.EmailRequest;
import com.snowCool.service.EmailService;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from:}")
    private String defaultFrom;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendSimpleEmail(EmailRequest request) throws Exception {
        if (request == null || request.getTo() == null || request.getTo().isEmpty()) {
            throw new IllegalArgumentException("Email 'to' address is required");
        }

        SimpleMailMessage msg = new SimpleMailMessage();
        String from = (defaultFrom == null || defaultFrom.isBlank()) ? mailUsername : defaultFrom;
        if (from != null && !from.isBlank()) msg.setFrom(from);

        List<String> to = request.getTo();
        msg.setTo(to.toArray(new String[0]));
        msg.setSubject(request.getSubject() == null ? "(no subject)" : request.getSubject());
        msg.setText(request.getBody() == null ? "" : request.getBody());

        if (request.getCc() != null && !request.getCc().isEmpty()) {
            msg.setCc(request.getCc().toArray(new String[0]));
        }
        if (request.getBcc() != null && !request.getBcc().isEmpty()) {
            msg.setBcc(request.getBcc().toArray(new String[0]));
        }

        mailSender.send(msg);
    }
    // ...

    @Override
    public void sendEmailWithAttachment(EmailRequest request, byte[] attachmentContent,
                                        String attachmentName, String mimeType) throws Exception {

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        String from = (defaultFrom != null && !defaultFrom.isBlank()) ? defaultFrom : mailUsername;
        if (from != null && !from.isBlank()) {
            helper.setFrom(from);
        }

        helper.setTo(request.getTo().toArray(new String[0]));
        helper.setSubject(request.getSubject() != null ? request.getSubject() : "(no subject)");
        helper.setText(request.getBody() != null ? request.getBody() : "");

        if (request.getCc() != null && !request.getCc().isEmpty()) {
            helper.setCc(request.getCc().toArray(new String[0]));
        }
        if (request.getBcc() != null && !request.getBcc().isEmpty()) {
            helper.setBcc(request.getBcc().toArray(new String[0]));
        }

        // Attach PDF
        helper.addAttachment(attachmentName, new ByteArrayResource(attachmentContent), mimeType);

        mailSender.send(mimeMessage);
    }
}
