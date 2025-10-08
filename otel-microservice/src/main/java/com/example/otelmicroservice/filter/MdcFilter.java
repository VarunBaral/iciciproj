package com.example.otelmicroservice.filter;

import java.io.IOException;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class MdcFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;

        try {
            String ip = request.getRemoteAddr();
            String method = request.getMethod();
            String endpoint = request.getRequestURI();

            MDC.put("ip", ip);
            MDC.put("method", method);
            MDC.put("endpoint", method + " " + endpoint);

            chain.doFilter(req, res);
        } finally {
            MDC.remove("ip");
            MDC.remove("method");
            MDC.remove("endpoint");
        }
    }
}
