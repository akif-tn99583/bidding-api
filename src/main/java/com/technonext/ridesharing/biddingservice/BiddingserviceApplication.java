package com.technonext.ridesharing.biddingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BiddingserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(BiddingserviceApplication.class, args);
	}

}
