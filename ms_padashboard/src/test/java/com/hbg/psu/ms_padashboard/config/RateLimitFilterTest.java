package com.hbg.psu.ms_padashboard.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RateLimitFilterTest {

    private final RateLimitFilter filter = new RateLimitFilter();

    private int send(String method, String path, String ip) throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest(method, path);
        req.setRemoteAddr(ip);
        MockHttpServletResponse res = new MockHttpServletResponse();
        filter.doFilter(req, res, new MockFilterChain());
        return res.getStatus();
    }

    @Test
    void sixthRegistrationInAMinuteIsRejected() throws Exception {
        for (int i = 0; i < 5; i++) {
            assertThat(send("POST", "/api/v1/sensors", "10.0.0.1")).isEqualTo(200);
        }
        assertThat(send("POST", "/api/v1/sensors", "10.0.0.1")).isEqualTo(429);
    }

    @Test
    void limitIsPerIpAddress() throws Exception {
        for (int i = 0; i < 5; i++) {
            send("POST", "/api/v1/sensors", "10.0.0.1");
        }
        assertThat(send("POST", "/api/v1/sensors", "10.0.0.1")).isEqualTo(429);
        assertThat(send("POST", "/api/v1/sensors", "10.0.0.2")).isEqualTo(200);
    }

    @Test
    void readingTheSensorListIsNotLimited() throws Exception {
        for (int i = 0; i < 100; i++) {
            assertThat(send("GET", "/api/v1/sensors", "10.0.0.1")).isEqualTo(200);
        }
    }

    @Test
    void purpleAirCallsAllowSixtyPerMinute() throws Exception {
        for (int i = 0; i < 60; i++) {
            assertThat(send("GET", "/api/v1/purpleair/sensors/1", "10.0.0.1")).isEqualTo(200);
        }
        assertThat(send("GET", "/api/v1/purpleair/sensors/1", "10.0.0.1")).isEqualTo(429);
    }
}
