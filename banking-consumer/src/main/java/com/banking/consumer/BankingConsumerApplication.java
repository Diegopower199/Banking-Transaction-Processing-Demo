package com.banking.consumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BankingConsumerApplication {

	public static void main(String[] args) {
		SpringApplication.run(BankingConsumerApplication.class, args);
	}

}
