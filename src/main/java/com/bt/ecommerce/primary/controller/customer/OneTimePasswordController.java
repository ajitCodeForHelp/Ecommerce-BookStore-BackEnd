package com.bt.ecommerce.primary.controller.customer;

import com.bt.ecommerce.annotation.TranslateResponseMessage;
import com.bt.ecommerce.bean.ResponsePacket;
import com.bt.ecommerce.exception.BadRequestException;
import com.bt.ecommerce.exception.OtpGuardException;
import com.bt.ecommerce.security.otp.CaptchaService;
import com.bt.ecommerce.security.otp.ClientIpResolver;
import com.bt.ecommerce.security.otp.OtpRateLimiter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.LinkedHashMap;
import java.util.Map;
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

    @Autowired private OtpRateLimiter otpRateLimiter;
    @Autowired private CaptchaService captchaService;
    @Autowired private ClientIpResolver clientIpResolver;

    /** Returns a fresh one-time captcha image. Must be solved and sent along with generateOtpNew_v1. */
    @GetMapping("/captcha")
    public ResponseEntity<ResponsePacket> captcha(HttpServletRequest httpRequest) throws OtpGuardException {
        otpRateLimiter.checkAndCountCaptchaFetch(clientIpResolver.resolve(httpRequest));
        String[] captcha = captchaService.generate();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("captchaId", captcha[0]);
        body.put("image", captcha[1]);
        body.put("captchaRequired", captchaService.isEnabled());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ResponsePacket.builder().errorCode(0).responsePacket(body).build());
    }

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

        String ip = clientIpResolver.resolve(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        log.info(
                "OTP_REQUEST ip={} mobile={} userAgent={} -------  ",
                ip,
                maskMobile(generateOtp.getMobile()),
                userAgent
        );

        // Cheap structural check first, so garbage never reaches the SMS provider
        if (generateOtp.getMobile() == null || !generateOtp.getMobile().matches("^[0-9]{6,15}$")) {
            throw new BadRequestException("Please enter a valid mobile number.");
        }

        // 1) per IP limit (counted for every call, so captcha guessing is throttled as well)
        otpRateLimiter.checkAndCountIp(ip);
        // 2) captcha (single use)
        captchaService.verify(generateOtp.getCaptchaId(), generateOtp.getCaptchaAnswer());
        // 3) per mobile cooldown / limit + global hourly SMS cap
        otpRateLimiter.checkAndCountMobileAndGlobal(generateOtp.getMobile());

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

    private static String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 4) return "****";
        return "******" + mobile.substring(mobile.length() - 4);
    }

}
