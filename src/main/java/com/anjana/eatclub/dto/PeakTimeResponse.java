package com.anjana.eatclub.dto;

import java.time.LocalTime;

public record PeakTimeResponse(	
		LocalTime peakTimeStart,
		LocalTime peakTimeEnd) {}
