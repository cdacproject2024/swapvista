package com.swapvista.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import com.swapvista.dto.BidEventDto;
import com.swapvista.dto.CommonApiResponse;
import com.swapvista.dto.ProductOfferRequestDto;
import com.swapvista.entity.Product;
import com.swapvista.entity.ProductOffer;
import com.swapvista.entity.User;
import com.swapvista.service.ProductOfferService;
import com.swapvista.service.ProductService;
import com.swapvista.service.UserService;
import com.swapvista.utility.Constants.ProductOfferStatus;
import com.swapvista.utility.Constants.ProductStatus;

@ExtendWith(MockitoExtension.class)
class ProductOfferResourceTest {

	@Mock
	private ProductService productService;

	@Mock
	private UserService userService;

	@Mock
	private ProductOfferService productOfferService;

	@Mock
	private SimpMessagingTemplate messagingTemplate;

	@InjectMocks
	private ProductOfferResource productOfferResource;

	@Test
	void addProductOffer_rejectsBidBelowAskingPrice() {
		User seller = new User();
		seller.setId(10);
		User buyer = new User();
		buyer.setId(20);
		buyer.setWalletAmount(new BigDecimal("5000"));

		Product product = new Product();
		product.setId(1);
		product.setPrice(new BigDecimal("1000"));
		product.setStatus(ProductStatus.AVAILABLE.value());
		product.setEndDate(String.valueOf(System.currentTimeMillis() + Duration.ofHours(2).toMillis()));
		product.setSeller(seller);

		when(productService.getProductById(1)).thenReturn(product);
		when(userService.getUserById(20)).thenReturn(buyer);

		ProductOfferRequestDto req = new ProductOfferRequestDto();
		req.setProductId(1);
		req.setUserId(20);
		req.setAmount(new BigDecimal("900"));

		ResponseEntity<CommonApiResponse> res = productOfferResource.addProductOffer(req);
		assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
		assertFalse(res.getBody().isSuccess());
	}

	@Test
	void addProductOffer_rejectsExpiredAuction() {
		User seller = new User();
		seller.setId(10);
		User buyer = new User();
		buyer.setId(20);
		buyer.setWalletAmount(new BigDecimal("5000"));

		Product product = new Product();
		product.setId(1);
		product.setPrice(new BigDecimal("1000"));
		product.setStatus(ProductStatus.AVAILABLE.value());
		product.setEndDate(String.valueOf(System.currentTimeMillis() - 1000));
		product.setSeller(seller);

		when(productService.getProductById(1)).thenReturn(product);
		when(userService.getUserById(20)).thenReturn(buyer);

		ProductOfferRequestDto req = new ProductOfferRequestDto();
		req.setProductId(1);
		req.setUserId(20);
		req.setAmount(new BigDecimal("1500"));

		ResponseEntity<CommonApiResponse> res = productOfferResource.addProductOffer(req);
		assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
		assertFalse(res.getBody().isSuccess());
	}

	@Test
	void addProductOffer_rejectsSelfBidding() {
		User seller = new User();
		seller.setId(10);
		seller.setWalletAmount(new BigDecimal("5000"));

		Product product = new Product();
		product.setId(1);
		product.setPrice(new BigDecimal("1000"));
		product.setStatus(ProductStatus.AVAILABLE.value());
		product.setEndDate(String.valueOf(System.currentTimeMillis() + Duration.ofHours(2).toMillis()));
		product.setSeller(seller);

		when(productService.getProductById(1)).thenReturn(product);
		when(userService.getUserById(10)).thenReturn(seller);

		ProductOfferRequestDto req = new ProductOfferRequestDto();
		req.setProductId(1);
		req.setUserId(10);
		req.setAmount(new BigDecimal("1500"));

		ResponseEntity<CommonApiResponse> res = productOfferResource.addProductOffer(req);
		assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
		assertFalse(res.getBody().isSuccess());
	}

	@Test
	void addProductOffer_savesAndBroadcastsWebSocketEvent() {
		User seller = new User();
		seller.setId(10);
		User buyer = new User();
		buyer.setId(20);
		buyer.setWalletAmount(new BigDecimal("5000"));

		Product product = new Product();
		product.setId(1);
		product.setName("Camera");
		product.setPrice(new BigDecimal("1000"));
		product.setStatus(ProductStatus.AVAILABLE.value());
		product.setEndDate(String.valueOf(System.currentTimeMillis() + Duration.ofHours(2).toMillis()));
		product.setSeller(seller);

		ProductOffer saved = new ProductOffer();
		saved.setId(99);
		saved.setAmount(new BigDecimal("1500"));
		saved.setProduct(product);
		saved.setUser(buyer);
		saved.setStatus(ProductOfferStatus.ACTIVE.value());

		when(productService.getProductById(1)).thenReturn(product);
		when(userService.getUserById(20)).thenReturn(buyer);
		when(productOfferService.addOffer(any(ProductOffer.class))).thenReturn(saved);
		when(productOfferService.getOffersByProductAndStatus(eq(product), any())).thenReturn(List.of(saved));

		ProductOfferRequestDto req = new ProductOfferRequestDto();
		req.setProductId(1);
		req.setUserId(20);
		req.setAmount(new BigDecimal("1500"));

		ResponseEntity<CommonApiResponse> res = productOfferResource.addProductOffer(req);
		assertEquals(HttpStatus.OK, res.getStatusCode());
		assertTrue(res.getBody().isSuccess());
		verify(messagingTemplate).convertAndSend(eq("/topic/product/1/bids"), any(BidEventDto.class));
	}

}
