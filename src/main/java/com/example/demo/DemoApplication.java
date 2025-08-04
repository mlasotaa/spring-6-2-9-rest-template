package com.example.demo;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class DemoApplication implements CommandLineRunner {

	private final RestTemplate restTemplate;

	@Autowired
	public DemoApplication(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}


	@Override
	public void run(String... args) {
		testExchange();
	}

	void testExchange(){
		String url = "http://localhost:8080/api/hello";
		ResponseEntity<String> response = restTemplate.exchange(
				url,
				HttpMethod.POST,
				new HttpEntity<>("hello world", new HttpHeaders()),
				String.class
		);
		System.out.println("▶ Response from controller: " + response.getBody());
	}
}