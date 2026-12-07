package com.anjana.eatclub.controller;

import java.time.LocalTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.anjana.eatclub.dto.DealsResponse;
import com.anjana.eatclub.dto.PeakTimeResponse;
import com.anjana.eatclub.service.DealsService;

@RestController
@RequestMapping("/api/deals")
public class DealsController {
	
	private final DealsService dealsService;
	
	public DealsController(DealsService dealsService) {
		this.dealsService = dealsService;
	}

	@GetMapping
	public DealsResponse getAllDealsByTime(@RequestParam("timeOfDay")  @DateTimeFormat(pattern = "HH:mm") LocalTime timeOfDay) {
		return dealsService.getAllDealsByTime(timeOfDay);
	}
	
	@GetMapping("/peak-time")
	public PeakTimeResponse getDealPeakTime() {
		return dealsService.getDealPeakTime();
	}
}
