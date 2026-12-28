package com.seaman.interceptor;

import com.seaman.constant.AppSys;
import com.seaman.utils.HttpsUtils;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class APIInterceptorTest {

    private final APIInterceptor interceptor = new APIInterceptor(mock(HttpsUtils.class));
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @Test
    void acceptsLanguageWithoutDeviceOrCorrelationHeaders() throws Exception {
        request.addHeader("language", "TH");
        assertTrue(interceptor.preHandle(request, response, new Object()));
    }

    @Test
    void acceptsEmptyOptionalHeaders() throws Exception {
        request.addHeader("language", "TH");
        request.addHeader("devicemodel", "");
        request.addHeader("deviceinfo", "");
        request.addHeader("correlationid", "");
        assertTrue(interceptor.preHandle(request, response, new Object()));
    }

    @Test
    void defaultsToThaiWithoutLanguage() throws Exception {
        assertTrue(interceptor.preHandle(request, response, new Object()));
        assertEquals("TH", request.getAttribute(AppSys.LANGUAGE));
    }

    @Test
    void defaultsToThaiForBlankLanguage() throws Exception {
        request.addHeader("Language", "   ");
        assertTrue(interceptor.preHandle(request, response, new Object()));
        assertEquals("TH", request.getAttribute(AppSys.LANGUAGE));
    }

    @Test
    void preservesExplicitLanguage() throws Exception {
        request.addHeader("Language", "EN");
        assertTrue(interceptor.preHandle(request, response, new Object()));
        assertEquals("EN", request.getAttribute(AppSys.LANGUAGE));
    }
}
