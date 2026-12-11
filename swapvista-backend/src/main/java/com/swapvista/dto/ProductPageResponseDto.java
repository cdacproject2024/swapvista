package com.swapvista.dto;

import java.util.ArrayList;
import java.util.List;

import com.swapvista.entity.Product;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductPageResponseDto extends CommonApiResponse {

	private List<Product> products = new ArrayList<>();
	private int currentPage;
	private int totalPages;
	private long totalElements;
	private int pageSize;
	private boolean hasNext;
	private boolean hasPrevious;

}
