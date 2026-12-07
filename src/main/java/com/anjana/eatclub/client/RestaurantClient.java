package com.anjana.eatclub.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.anjana.eatclub.model.RestaurantData;

@Component
public class RestaurantClient {

	private final RestClient restClient;
	private final String apiUrl; 
	
	public RestaurantClient(RestClient.Builder builder, @Value("${restaurant.data.api.url}") String apiUrl) {
		this.restClient = builder.build(); 
		this.apiUrl = apiUrl;
	}
	
	public RestaurantData fetchRestaurantData() {
		
		return restClient.get()
				.uri(apiUrl)
				.retrieve()
				.body(RestaurantData.class);
	}
}
 