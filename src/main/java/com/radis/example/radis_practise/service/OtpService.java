package com.radis.example.radis_practise.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class OtpService {

    private static final Logger logger= LoggerFactory.getLogger(OtpService.class);

    @Autowired
    private StringRedisTemplate  redisTemplate;
    @Autowired
    private EmailService emailService;

    private static final int OTP_TTL =300; //5 minutes
    private static final int COOLDOWN=300;
    private static final int MAX_ATTEMPTS=5;


    public String sendOtp(String email){
        String otpKey = "otp:"+email;
        String cooldownKey="otp:cooldown:"+email;
        //block spam resend
        if (Boolean.TRUE.equals(redisTemplate.hasKey(cooldownKey))){
            throw new RuntimeException("Wait before requesting new OTP");
        }
        String existingOtp=redisTemplate.opsForValue().get(otpKey);
        if (existingOtp!=null){
            // OTP still valid -> resend  same
            emailService.sendOtpMail(email,existingOtp);
            redisTemplate.opsForValue().set(cooldownKey,"1",COOLDOWN,TimeUnit.SECONDS);
            return "OTP resent";
        }
        String otp=String.valueOf(100000+ new Random().nextInt(900000));
        redisTemplate.opsForValue().set(otpKey,otp,OTP_TTL, TimeUnit.SECONDS);
        redisTemplate.opsForValue().set(cooldownKey,"1",COOLDOWN,TimeUnit.SECONDS);
        emailService.sendOtpMail(email,otp);
        return "successfully sent";
    }

    public void verifyOtp(String email, String otp){
        logger.info("user sent otp: {}",otp);
        String otpKey="otp:"+email;
        String attemptKey="otp:attempts:"+email;
        String savedOtp=redisTemplate.opsForValue().get(otpKey);
        logger.info("savedOtp: {}",savedOtp);
        if (savedOtp==null) {
            throw  new RuntimeException("OTP Expired");

        }
       Long attempts= redisTemplate.opsForValue().increment(attemptKey);
        if (attempts==1){
            redisTemplate.expire(attemptKey,OTP_TTL,TimeUnit.SECONDS);
        }
        if (attempts>MAX_ATTEMPTS){
            redisTemplate.delete(otpKey); // force expire OTP
            throw new RuntimeException("Too many attempts");
        }


        if (!savedOtp.equals(otp)) {
            throw new RuntimeException("Wrong OTP");
        }
        redisTemplate.delete(otpKey);
        redisTemplate.delete(attemptKey);
    }
}
