package com.lisi.fitness.fitness_platform2;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
@MapperScan("com.lisi.fitness.fitness_platform2.mapper")
public class FitnessPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(FitnessPlatformApplication.class, args);
	}

}
