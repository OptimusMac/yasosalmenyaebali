package ru.optimus.optishop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OptimusShopApplication {

	public static void main(String[] args) {
		SpringApplication.run(OptimusShopApplication.class, args);
	}

}
