package com.natymoo.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.natymoo.backend.security.CookieUtil;
import com.natymoo.backend.security.CustomUserDetailsService;
import com.natymoo.backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.mockito.Mockito.doReturn;

abstract class BaseControllerWebTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @MockBean
    protected JwtService jwtService;

    @MockBean
    protected CustomUserDetailsService customUserDetailsService;

    @MockBean
    protected CookieUtil cookieUtil;

    @MockBean
    protected Clock clock;

    @BeforeEach
    void configurarClockBase() {
        Clock fijo = Clock.fixed(Instant.parse("2026-11-22T18:00:00Z"), ZoneOffset.UTC);
        doReturn(fijo.instant()).when(clock).instant();
        doReturn(fijo.getZone()).when(clock).getZone();
    }
}