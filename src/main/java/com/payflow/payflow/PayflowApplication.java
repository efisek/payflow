package com.payflow.payflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class PayflowApplication {

	public static void main(String[] args) {
		SpringApplication.run(PayflowApplication.class, args);
	}
	ConfigurableApplicationContext ctx = SpringApplication.run(PayflowApplication.class, args);

        System.out.println("Bean count: " + ctx.getBeanDefinitionCount());
        System.out.println("PingController bean: " + ctx.getBean(PingController.class));
}
}
