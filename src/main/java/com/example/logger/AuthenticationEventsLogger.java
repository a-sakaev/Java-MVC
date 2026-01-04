package com.example.logger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationEventsLogger {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationEventsLogger.class);

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        Object principal = event.getAuthentication().getPrincipal();
        log.info("AUTH SUCCESS principal={}", principal);
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        Object principal = event.getAuthentication().getPrincipal();
        Exception ex = event.getException();
        log.warn("AUTH FAILURE principal={} reason={}", principal, ex.getClass().getSimpleName());
    }
}