package com.snowCool.service;

import com.snowCool.dto.EmailRequest;

public interface EmailService {
    void sendSimpleEmail(EmailRequest request) throws Exception;
    
    void sendEmailWithAttachment(EmailRequest request, byte[] attachmentContent, String attachmentName, String mimeType) throws Exception;
}

