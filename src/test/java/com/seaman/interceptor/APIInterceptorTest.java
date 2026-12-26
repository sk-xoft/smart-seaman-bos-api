package com.seaman.interceptor;

import com.seaman.exception.MissingParameterException;
import com.seaman.utils.HttpsUtils;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertThrows;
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
    void stillRequiresLanguage() {
        assertThrows(MissingParameterException.class,
                () -> interceptor.preHandle(request, response, new Object()));
    }
}
