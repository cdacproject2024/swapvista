package com.swapvista.dto;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AdminAnalyticsDto extends CommonApiResponse {

	private long totalCustomers;
	private long totalCategories;
	private long activeAuctions;
	private long soldAuctions;
	private long unsoldAuctions;
	private long totalOrders;
	private BigDecimal totalGmv = BigDecimal.ZERO;
	private Map<String, Long> categoryBreakdown = new LinkedHashMap<>();

}
