package com.capg.NotificationService.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
@RequiredArgsConstructor
public class EmailTemplateService {

    private final TemplateEngine templateEngine;

    /**
     * Builds an HTML string from the generic email template
     */
    public String buildGenericEmail(String title, String message, String buttonText, String buttonUrl) {
        Context context = new Context();
        context.setVariable("title", title);
        context.setVariable("message", message);
        
        // Optional CTA button
        context.setVariable("buttonText", buttonText);
        context.setVariable("buttonUrl", buttonUrl);
        
        return templateEngine.process("generic-email", context);
    }
    
    /**
     * Builds an HTML string from the generic email template without a CTA button
     */
    public String buildGenericEmail(String title, String message) {
        return buildGenericEmail(title, message, null, null);
    }
}
