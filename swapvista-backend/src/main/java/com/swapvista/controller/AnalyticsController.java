package com.swapvista.controller;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.swapvista.dao.CategoryDao;
import com.swapvista.dao.OrdersDao;
import com.swapvista.dao.ProductDao;
import com.swapvista.dao.UserDao;
import com.swapvista.dto.AdminAnalyticsDto;
import com.swapvista.entity.Orders;
import com.swapvista.entity.Product;
import com.swapvista.utility.Constants.ProductStatus;
import com.swapvista.utility.Constants.UserRole;
import com.swapvista.utility.Constants.UserStatus;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("api/admin")
public class AnalyticsController {

	@Autowired
	private UserDao userDao;

	@Autowired
	private CategoryDao categoryDao;

	@Autowired
	private ProductDao productDao;

	@Autowired
	private OrdersDao ordersDao;

	@GetMapping("/analytics")
	@Operation(summary = "Api to fetch platform-wide auction analytics for Admin")
	public ResponseEntity<AdminAnalyticsDto> getAnalytics() {
		AdminAnalyticsDto dto = new AdminAnalyticsDto();

		dto.setTotalCustomers(userDao.findByRoleAndStatus(UserRole.ROLE_CUSTOMER.value(), UserStatus.ACTIVE.value()).size());
		dto.setTotalCategories(categoryDao.count());
		dto.setActiveAuctions(productDao.countByStatusIn(Arrays.asList(ProductStatus.AVAILABLE.value())));
		dto.setSoldAuctions(productDao.countByStatusIn(Arrays.asList(ProductStatus.SOLD.value())));
		dto.setUnsoldAuctions(productDao.countByStatusIn(Arrays.asList(ProductStatus.UNSOLD.value())));

		List<Orders> orders = ordersDao.findAll();
		dto.setTotalOrders(orders.size());

		BigDecimal gmv = orders.stream()
				.filter(o -> o.getProductOffer() != null && o.getProductOffer().getAmount() != null)
				.map(o -> o.getProductOffer().getAmount())
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		dto.setTotalGmv(gmv);

		List<Product> allProducts = productDao.findAll();
		Map<String, Long> breakdown = allProducts.stream()
				.filter(p -> p.getCategory() != null && p.getCategory().getName() != null)
				.collect(Collectors.groupingBy(
						p -> p.getCategory().getName(),
						LinkedHashMap::new,
						Collectors.counting()));
		dto.setCategoryBreakdown(breakdown);

		dto.setSuccess(true);
		dto.setResponseMessage("Analytics fetched successfully");
		return ResponseEntity.ok(dto);
	}

}
