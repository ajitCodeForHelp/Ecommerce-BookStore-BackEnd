package com.bt.ecommerce.exception;

import com.bt.ecommerce.bean.ResponsePacket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.util.Locale;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @Autowired private ResourceBundleMessageSource messageSource;

    // 500 > Internal Server Error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> globalExceptionHandling(Exception e, WebRequest request) {
        log.error(e.getMessage());
        e.printStackTrace();
        return new ResponseEntity<>(ResponsePacket.builder()
                .errorCode(1)
                .message(e.getMessage())
                .build(), HttpStatus.OK);
    }

    // OTP abuse protection > captcha failed (errorCode 2) / rate limited (errorCode 3)
    @ExceptionHandler(OtpGuardException.class)
    public ResponseEntity<?> otpGuardExceptionHandling(OtpGuardException e) {
        ResponseEntity.BodyBuilder response = ResponseEntity.ok();
        if (e.getErrorCode() == OtpGuardException.RATE_LIMITED && e.getRetryAfterSeconds() > 0) {
            response.header("Retry-After", String.valueOf(e.getRetryAfterSeconds()));
        }
        return response.body(ResponsePacket.builder()
                .errorCode(e.getErrorCode())
                .message(e.getMessage())
                .responsePacket(e.getRetryAfterSeconds() > 0
                        ? java.util.Map.of("retryAfterSeconds", e.getRetryAfterSeconds())
                        : null)
                .build());
    }

    // 400 > Bad Request
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<?> invalidDataExceptionHandling(Locale locale, BadRequestException e, WebRequest request) {
        log.debug(e.getMessage());
        String message = e.getMessage();
        if (message.startsWith("ecommerce")) {
            message = messageSource.getMessage(e.getMessage(), null, locale);
        }
        return new ResponseEntity<>(ResponsePacket.builder()
                .errorCode(1)
                .message(message)
                .build(), HttpStatus.OK);
    }

}
