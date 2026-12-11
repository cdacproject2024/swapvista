package com.swapvista.scheduler;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;

import com.swapvista.entity.Orders;
import com.swapvista.entity.Product;
import com.swapvista.entity.ProductOffer;
import com.swapvista.entity.User;
import com.swapvista.service.OrderService;
import com.swapvista.service.ProductOfferService;
import com.swapvista.service.ProductService;
import com.swapvista.service.UserService;
import com.swapvista.utility.Constants.OrderStatus;
import com.swapvista.utility.Constants.ProductOfferStatus;
import com.swapvista.utility.Constants.ProductStatus;
import com.swapvista.utility.Helper;

@Component
@EnableScheduling
public class UpdateProductOrderTask {

	private static final Logger LOG = LoggerFactory.getLogger(UpdateProductOrderTask.class);
	private static final DateTimeFormatter ORDER_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

	@Autowired
	private ProductService productService;

	@Autowired
	private ProductOfferService productOfferService;

	@Autowired
	private OrderService orderService;

	@Autowired
	private UserService userService;

	private TransactionTemplate transactionTemplate;

	@Autowired
	public void setTransactionManager(PlatformTransactionManager transactionManager) {
		this.transactionTemplate = new TransactionTemplate(transactionManager);
	}

	@Scheduled(fixedRate = 60000)
	public void updateProductOffers() {
		LOG.debug("PRODUCT ORDER UPDATE TASK START");

		String nowEpochMillis = String.valueOf(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());

		List<Product> expiredProducts = this.productService.findByStatusInAndEndDateLessThanEqual(
				Arrays.asList(ProductStatus.AVAILABLE.value()), nowEpochMillis);

		if (CollectionUtils.isEmpty(expiredProducts)) {
			LOG.debug("No expired available products found");
			return;
		}

		for (Product product : expiredProducts) {
			try {
				transactionTemplate.executeWithoutResult(status -> settleProduct(product.getId()));
			} catch (Exception ex) {
				LOG.error("Failed to settle expired product id={}", product.getId(), ex);
			}
		}

		LOG.debug("PRODUCT ORDER UPDATE TASK END");
	}

	private void settleProduct(int productId) {
		Product product = this.productService.getProductById(productId);
		if (product == null || !ProductStatus.AVAILABLE.value().equals(product.getStatus())) {
			return;
		}

		List<ProductOffer> offers = this.productOfferService.getOffersByProductAndStatus(
				product, Arrays.asList(ProductOfferStatus.ACTIVE.value()));

		if (CollectionUtils.isEmpty(offers)) {
			product.setStatus(ProductStatus.UNSOLD.value());
			productService.updateProduct(product);
			LOG.info("Product id={} marked UNSOLD (no active offers)", productId);
			return;
		}

		Optional<ProductOffer> maxOffer = offers.stream()
				.max(Comparator.comparing(ProductOffer::getAmount));

		ProductOffer biggestOffer = maxOffer.get();

		product.setStatus(ProductStatus.SOLD.value());
		product.setBuyer(biggestOffer.getUser());
		productService.updateProduct(product);

		for (ProductOffer offer : offers) {
			if (offer.getId() == biggestOffer.getId()) {
				offer.setStatus(ProductOfferStatus.WIN.value());
			} else {
				offer.setStatus(ProductOfferStatus.LOSE.value());
			}
			productOfferService.updateOffer(offer);
		}

		Orders order = new Orders();
		order.setOrderId(Helper.generateOrderId());
		order.setUser(biggestOffer.getUser());
		order.setProduct(product);
		order.setQuantity(product.getQuantity());
		order.setOrderTime(LocalDateTime.now().format(ORDER_DATE_FORMATTER));
		order.setStatus(OrderStatus.PENDING_SHIPMENT.value());
		order.setProductOffer(biggestOffer);
		orderService.addOrder(Arrays.asList(order));

		User customer = biggestOffer.getUser();
		customer.setWalletAmount(customer.getWalletAmount().subtract(biggestOffer.getAmount()));
		this.userService.updateUser(customer);

		User seller = product.getSeller();
		seller.setWalletAmount(seller.getWalletAmount().add(biggestOffer.getAmount()));
		this.userService.updateUser(seller);

		LOG.info("Settled product id={} -> SOLD to userId={}, orderId={}",
				productId, customer.getId(), order.getOrderId());
	}

}
