package com.capg.AdminService.config;

import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FeignHeaderPropagationConfigTest {

    private FeignHeaderPropagationConfig config;

    @BeforeEach
    void setUp() {
        config = new FeignHeaderPropagationConfig();
    }

    @Test
    void requestInterceptor_ShouldAddHeadersFromRequest() {
        RequestTemplate template = mock(RequestTemplate.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        ServletRequestAttributes attributes = mock(ServletRequestAttributes.class);
        when(attributes.getRequest()).thenReturn(request);

        when(request.getHeader("Authorization")).thenReturn("Bearer token");
        when(request.getHeader("X-User-Id")).thenReturn("100");
        when(request.getHeader("X-User-Role")).thenReturn("ADMIN");

        try (MockedStatic<RequestContextHolder> holder = Mockito.mockStatic(RequestContextHolder.class)) {
            holder.when(RequestContextHolder::getRequestAttributes).thenReturn(attributes);

            config.forwardIncomingHeaders().apply(template);

            verify(template).header("Authorization", "Bearer token");
            verify(template).header("X-User-Id", "100");
            verify(template).header("X-User-Role", "ADMIN");
        }
    }

    @Test
    void requestInterceptor_ShouldNotAddHeaders_WhenNoRequestAttributes() {
        RequestTemplate template = mock(RequestTemplate.class);

        try (MockedStatic<RequestContextHolder> holder = Mockito.mockStatic(RequestContextHolder.class)) {
            holder.when(RequestContextHolder::getRequestAttributes).thenReturn(null);

            config.forwardIncomingHeaders().apply(template);

            verify(template, never()).header(anyString(), anyString());
        }
    }

    @Test
    void requestInterceptor_ShouldNotAddHeaders_WhenHeadersAreNull() {
        RequestTemplate template = mock(RequestTemplate.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        ServletRequestAttributes attributes = mock(ServletRequestAttributes.class);
        when(attributes.getRequest()).thenReturn(request);

        when(request.getHeader("Authorization")).thenReturn(null);
        when(request.getHeader("X-User-Id")).thenReturn(null);
        when(request.getHeader("X-User-Role")).thenReturn(null);

        try (MockedStatic<RequestContextHolder> holder = Mockito.mockStatic(RequestContextHolder.class)) {
            holder.when(RequestContextHolder::getRequestAttributes).thenReturn(attributes);

            config.forwardIncomingHeaders().apply(template);

            verify(template, never()).header(anyString(), anyString());
        }
    }
}
