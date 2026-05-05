package com.userRegistration;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UserRegistrationapiApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserRegistrationapiApplication.class, args);
		System.out.println("welcome");
	}

}
