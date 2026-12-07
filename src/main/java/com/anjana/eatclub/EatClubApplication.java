package com.anjana.eatclub;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.anjana.eatclub.client.RestaurantClient;
import com.anjana.eatclub.model.RestaurantData;
import com.anjana.eatclub.service.DealsService;

@SpringBootApplication
public class EatClubApplication {

	public static void main(String[] args) {
		SpringApplication.run(EatClubApplication.class, args);
	}
	
	@Bean
	CommandLineRunner testClient(RestaurantClient restaurantClient) {
	    return args -> {
	        RestaurantData data = restaurantClient.fetchRestaurantData();
	        System.out.println(data);
	        
	    };
	}

}
