package com.swapvista.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidEventDto {

	private int offerId;
	private int productId;
	private String productName;
	private int bidderId;
	private BigDecimal amount;
	private BigDecimal highestBid;
	private String dateTime;
	private String status;

}
