package com.example.IdeaEvaluationApplication;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@EnableRetry
@SpringBootApplication
public class IdeaEvaluationApplication {

	public static void main(String[] args) {
		SpringApplication.run(IdeaEvaluationApplication.class, args);
	}

}
