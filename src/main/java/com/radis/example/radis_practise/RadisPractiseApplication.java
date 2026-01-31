package com.radis.example.radis_practise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RadisPractiseApplication {

	public static void main(String[] args) {
		SpringApplication.run(RadisPractiseApplication.class, args);
	}

}

//Rules implemented
//
//• one OTP per email
//• OTP expires in 5 minutes
//• resend allowed only after expiry
//• same OTP reused if still valid


//Data flow (real system)

//Request OTP → Redis check
//   ↓ exists & not expired → resend same OTP
//   ↓ not exists/expired → generate new OTP → save in Redis (5 min TTL)


//1️. Redis structure  Key: otp:email@gmail.com  Value: 123456 TTL: 300 seconds


//What is cooldown?

//A temporary lock after sending OTP.

//It means:

//		👉 user must wait before requesting again