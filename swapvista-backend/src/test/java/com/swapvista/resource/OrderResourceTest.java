package com.swapvista.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.swapvista.dto.CommonApiResponse;
import com.swapvista.dto.OrderStatusUpdateRequestDto;
import com.swapvista.entity.Orders;
import com.swapvista.entity.Product;
import com.swapvista.entity.User;
import com.swapvista.service.OrderService;
import com.swapvista.service.UserService;
import com.swapvista.utility.Constants.OrderStatus;

@ExtendWith(MockitoExtension.class)
class OrderResourceTest {

	@Mock
	private UserService userService;

	@Mock
	private OrderService orderService;

	@InjectMocks
	private OrderResource orderResource;

	@Test
	void updateOrderStatus_allowsSellerToMarkShipped() {
		User seller = new User();
		seller.setId(5);
		Product product = new Product();
		product.setSeller(seller);

		Orders order = new Orders();
		order.setOrderId("ORD-123");
		order.setProduct(product);
		order.setStatus(OrderStatus.PENDING_SHIPMENT.value());

		when(orderService.getOrdersByOrderId("ORD-123")).thenReturn(List.of(order));

		OrderStatusUpdateRequestDto req = new OrderStatusUpdateRequestDto();
		req.setOrderId("ORD-123");
		req.setSellerId(5);
		req.setStatus(OrderStatus.SHIPPED.value());

		ResponseEntity<CommonApiResponse> res = orderResource.updateOrderStatus(req);
		assertEquals(HttpStatus.OK, res.getStatusCode());
		assertTrue(res.getBody().isSuccess());
		assertEquals(OrderStatus.SHIPPED.value(), order.getStatus());
		verify(orderService).updateOrder(order);
	}

	@Test
	void updateOrderStatus_rejectsUnauthorizedSeller() {
		User seller = new User();
		seller.setId(5);
		Product product = new Product();
		product.setSeller(seller);

		Orders order = new Orders();
		order.setOrderId("ORD-123");
		order.setProduct(product);

		when(orderService.getOrdersByOrderId("ORD-123")).thenReturn(List.of(order));

		OrderStatusUpdateRequestDto req = new OrderStatusUpdateRequestDto();
		req.setOrderId("ORD-123");
		req.setSellerId(99);
		req.setStatus(OrderStatus.SHIPPED.value());

		ResponseEntity<CommonApiResponse> res = orderResource.updateOrderStatus(req);
		assertEquals(HttpStatus.FORBIDDEN, res.getStatusCode());
		assertFalse(res.getBody().isSuccess());
	}

	@Test
	void updateOrderStatus_rejectsInvalidStatus() {
		OrderStatusUpdateRequestDto req = new OrderStatusUpdateRequestDto();
		req.setOrderId("ORD-123");
		req.setSellerId(5);
		req.setStatus("UnknownStatus");

		ResponseEntity<CommonApiResponse> res = orderResource.updateOrderStatus(req);
		assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
		assertFalse(res.getBody().isSuccess());
	}

}
