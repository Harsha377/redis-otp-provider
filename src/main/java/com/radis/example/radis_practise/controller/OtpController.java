package com.radis.example.radis_practise.controller;


import com.radis.example.radis_practise.service.OtpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/otp")
public class OtpController {

    @Autowired
    private OtpService service;

    @PostMapping("/send")
    public String send(@RequestParam String email){
        return service.sendOtp(email);
    }

    @PostMapping("/verify")
    public String verify(@RequestParam String email,@RequestParam String otp){
        service.verifyOtp(email, otp);
        return "Verified";
    }
}
