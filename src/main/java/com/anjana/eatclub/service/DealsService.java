package com.anjana.eatclub.service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;

import org.springframework.stereotype.Service;

import com.anjana.eatclub.client.RestaurantClient;
import com.anjana.eatclub.dto.DealResponse;
import com.anjana.eatclub.dto.DealsResponse;
import com.anjana.eatclub.dto.PeakTimeResponse;
import com.anjana.eatclub.model.Deal;
import com.anjana.eatclub.model.Restaurant;
import com.anjana.eatclub.model.RestaurantData;

@Service
public class DealsService {
	
	private final RestaurantClient client;
	
	private static final DateTimeFormatter TIME_FORMATTER =
	        DateTimeFormatter.ofPattern("h:mma");

	
	public DealsService (RestaurantClient client) {
		this.client = client;
	}

	public DealsResponse getAllDealsByTime(LocalTime timeOfDay) {
		
		RestaurantData restaurantData = client.fetchRestaurantData();
		List<DealResponse> activeDeals = new ArrayList<DealResponse>();
		for (Restaurant restaurant : restaurantData.restaurants()) {
	        LocalTime restaurantOpen = parseTime(restaurant.open());
	        LocalTime restaurantClose = parseTime(restaurant.close());
	        
	        // Validate restaurant opening hours
	        if (!isWithinTimeRange(
	                timeOfDay, restaurantOpen, restaurantClose)) {
	            continue;
	        }
			for (Deal deal : restaurant.deals()) {
				LocalTime startTime = deal.open() != null ? parseTime(deal.open()) : restaurantOpen;
				LocalTime endTime = deal.close() != null ? parseTime(deal.close()) : restaurantClose;

	            // Validate deal availability
	            if (isWithinTimeRange(timeOfDay, startTime, endTime)) {
	                activeDeals.add(mapToDealResponse(restaurant, deal));
	            }
			}
		}
		
		return new DealsResponse(activeDeals);
	}
	
	public PeakTimeResponse getDealPeakTime() {
		RestaurantData restaurantData = client.fetchRestaurantData();
		TreeMap<LocalTime, Integer> dealTimeMap = new TreeMap<>();
		for (Restaurant restaurant : restaurantData.restaurants()) { 
	        LocalTime restaurantOpen = parseTime(restaurant.open());
	        LocalTime restaurantClose = parseTime(restaurant.close());
			for (Deal deal : restaurant.deals()) { 
	            LocalTime start = restaurantOpen;
	            LocalTime end = restaurantClose;
	            if (deal.open() != null && !deal.open().isBlank()) {
	                start = parseTime(deal.open());
	            }
	            if (deal.close() != null && !deal.close().isBlank()) {
	                end = parseTime(deal.close());
	            }
	            
	            // Restrict deals to restaurant operating hours
	            if (start.isBefore(restaurantOpen)) {
	                start = restaurantOpen;
	            }
	            if (end.isAfter(restaurantClose)) {
	                end = restaurantClose;
	            }
	            //Adding deal count and time
	            dealTimeMap.merge(start, 1, Integer::sum);
	            dealTimeMap.merge(end, -1, Integer::sum);
			}
		}
	    int currentCount = 0;
	    int maxCount = 0;
	    LocalTime peakStart = null;
	    LocalTime peakEnd = null;

	    for (LocalTime time : dealTimeMap.keySet()) {
	        currentCount += dealTimeMap.get(time);
	        LocalTime nextTime = dealTimeMap.higherKey(time);
	        if (nextTime == null) {
	            break;
	        }

	        if (currentCount > maxCount) {
	            maxCount = currentCount;
	            peakStart = time;
	            peakEnd = nextTime;
	        } else if (currentCount == maxCount
	                && maxCount > 0
	                && time.equals(peakEnd)) {
	            peakEnd = nextTime;
	        }
	    }
	    return new PeakTimeResponse(peakStart, peakEnd);
	}
	
	private LocalTime parseTime(String time) {
	    return LocalTime.parse(time, TIME_FORMATTER);
	}
	
	private boolean isWithinTimeRange(
	        LocalTime timeOfDay,
	        LocalTime startTime,
	        LocalTime endTime) {

	    if (startTime.isBefore(endTime)) {
	        // Normal operating hours - 3pm to 5pm
	        return !timeOfDay.isBefore(startTime)
	                && timeOfDay.isBefore(endTime);

	    } else if (startTime.isAfter(endTime)) {
	        // Overnight operating hours 10pm to 2am
	        return !timeOfDay.isBefore(startTime)
	                || timeOfDay.isBefore(endTime);
	    }

	    return false;
	}
	
	private DealResponse mapToDealResponse(
	        Restaurant restaurant, Deal deal) {

	    return new DealResponse(
	        restaurant.id(),
	        restaurant.name(),
	        restaurant.address1(),
	        restaurant.suburb(),
	        restaurant.open(),
	        restaurant.close(),
	        deal.id(),
	        Objects.toString(deal.discount(), null),
	        Objects.toString(deal.dineIn(), null),
	        Objects.toString(deal.lightning(), null),
	        Objects.toString(deal.qtyLeft(), null)
	    );
	}
}
