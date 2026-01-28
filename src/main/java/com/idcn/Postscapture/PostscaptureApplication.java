package com.idcn.Postscapture;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.cassandra.repository.config.EnableReactiveCassandraRepositories;


@SpringBootApplication
@ComponentScan(basePackages = {"com.idcn.Postscapture"})
@EnableReactiveCassandraRepositories(basePackages = {"com.idcn.Postscapture"})

public class PostscaptureApplication {

	public static void main(String[] args) {
		SpringApplication.run(PostscaptureApplication.class, args);
	}


}


