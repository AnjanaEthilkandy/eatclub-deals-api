package com.anjana.eatclub.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Restaurant(
		@JsonProperty("objectId") String id,
		String name,
		String address1,
		String suburb,
		List<String> cuisines,
		String imageLink,
		String open,
		String close,
		List<Deal> deals
		) {}
