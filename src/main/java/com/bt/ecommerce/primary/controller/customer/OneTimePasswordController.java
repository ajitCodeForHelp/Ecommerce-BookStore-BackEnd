package com.bt.ecommerce.primary.controller.customer;

import com.bt.ecommerce.annotation.TranslateResponseMessage;
import com.bt.ecommerce.bean.ResponsePacket;
import com.bt.ecommerce.exception.BadRequestException;
import com.bt.ecommerce.messaging.SmsComponent;
import com.bt.ecommerce.primary.controller._BaseController;
import com.bt.ecommerce.primary.dto.CustomerDto;
import com.bt.ecommerce.primary.dto.OtpDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/guest-customer/v1")
public class OneTimePasswordController extends _BaseController {

    private static final Logger logger = LogManager.getLogger(OneTimePasswordController.class);

//    @TranslateResponseMessage
//    @PostMapping("/generateOtp")
//    protected ResponseEntity<ResponsePacket> generateOtp(@Valid @RequestBody CustomerDto.GenerateOtp generateOtp , HttpServletRequest httpRequest) throws BadRequestException {
//
//        String ip = getClientIp(httpRequest);
//        String userAgent = httpRequest.getHeader("User-Agent");
//
//        log.info(
//                "OTP_REQUEST ip={} mobile={} userAgent={} -------  ",
//                ip,
//                "-------------",
//                userAgent
//        );
//
//
//        oneTimePasswordService.generateOtp(generateOtp);
//        return new ResponseEntity<>(ResponsePacket.builder()
//                .errorCode(0)
//                .message("ecommerce.common.message.otp_sent")
//                .build(), HttpStatus.OK);
//    }



    @TranslateResponseMessage
    @PostMapping("/generateOtpNew_v1")
    protected ResponseEntity<ResponsePacket> generateOtpNew_v1(@Valid @RequestBody CustomerDto.GenerateOtp generateOtp , HttpServletRequest httpRequest) throws BadRequestException {

        String ip = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        log.info(
                "OTP_REQUEST ip={} mobile={} userAgent={} -------  ",
                ip,
                "-------------",
                userAgent
        );


        oneTimePasswordService.generateOtp(generateOtp);
        return new ResponseEntity<>(ResponsePacket.builder()
                .errorCode(0)
                .message("ecommerce.common.message.otp_sent")
                .build(), HttpStatus.OK);
    }
    @TranslateResponseMessage
    @PostMapping("/sendOtpUsingOtpLess")
    public ResponseEntity<ResponsePacket> sendOtpUsingOtpLess(@RequestBody OtpDto.OTPLess otpBean) throws BadRequestException, IOException {
        oneTimePasswordService.sendOtpUsingOtpLess(otpBean.getIsdCode(), otpBean.getPhoneNumber());
        return new ResponseEntity<>(ResponsePacket.builder()
                .errorCode(0)
                .message("ecommerce.common.message.")
                .build(), HttpStatus.OK);
    }

    @TranslateResponseMessage
    @PostMapping("/verifyOtpUsingOtpLess")
    public ResponseEntity<ResponsePacket> verifyOtpUsingOtpLess(@RequestBody OtpDto.OTPVerify otpVerify) throws BadRequestException, IOException {
        oneTimePasswordService.verifyOtpUsingOtpLess(otpVerify);
        return new ResponseEntity<>(ResponsePacket.builder()
                .errorCode(0)
                .message("ecommerce.common.message.")
                .build(), HttpStatus.OK);
    }

    private String getClientIp(HttpServletRequest request) {

        String xForwardedFor = request.getHeader("X-Forwarded-For");

        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String realIp = request.getHeader("X-Real-IP");

        if (realIp != null && !realIp.isBlank()) {
            return realIp;
        }

        return request.getRemoteAddr();
    }

}
