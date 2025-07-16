package com.huatay.serviregistry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class ServiregistryApplication {

	public static void main(String[] args) {
		SpringApplication.run(ServiregistryApplication.class, args);
	}

}
