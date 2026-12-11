package com.swapvista.dto;

import lombok.Data;

@Data
public class OrderStatusUpdateRequestDto {

	private String orderId;
	private String status;
	private int sellerId;

}
