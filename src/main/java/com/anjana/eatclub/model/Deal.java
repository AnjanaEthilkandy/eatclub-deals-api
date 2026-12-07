package com.anjana.eatclub.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Deal (
		@JsonProperty("objectId") String id,
		Integer discount,
		Boolean dineIn,
		Boolean lightning,
		String open,
		String close,
		Integer qtyLeft
		) {}
