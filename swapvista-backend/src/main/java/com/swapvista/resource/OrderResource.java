package com.swapvista.resource;

import java.awt.Color;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.swapvista.dto.CommonApiResponse;
import com.swapvista.dto.OrderResponseDto;
import com.swapvista.dto.OrderStatusUpdateRequestDto;
import com.swapvista.entity.Orders;
import com.swapvista.entity.User;
import com.swapvista.service.OrderService;
import com.swapvista.service.UserService;
import com.swapvista.utility.Constants.OrderStatus;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;

@Component
@Transactional
public class OrderResource {

	private final Logger LOG = LoggerFactory.getLogger(OrderResource.class);

	private static final Set<String> VALID_ORDER_STATUSES = Set.of(
			OrderStatus.PENDING_SHIPMENT.value(),
			OrderStatus.SHIPPED.value(),
			OrderStatus.DELIVERED.value());

	@Autowired
	private UserService userService;

	@Autowired
	private OrderService orderService;

	public ResponseEntity<OrderResponseDto> fetchAllOrders() {
		LOG.info("Request received for fetching all orders");
		OrderResponseDto response = new OrderResponseDto();
		List<Orders> orders = this.orderService.getAllOrders();

		response.setOrders(orders);
		response.setResponseMessage(CollectionUtils.isEmpty(orders) ? "No orders found" : "Orders fetched successful");
		response.setSuccess(!CollectionUtils.isEmpty(orders));
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	public ResponseEntity<OrderResponseDto> fetchUserOrders(int userId) {
		LOG.info("Request received for fetching orders for userId={}", userId);
		OrderResponseDto response = new OrderResponseDto();

		if (userId == 0) {
			response.setResponseMessage("User Id missing");
			response.setSuccess(false);
			return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
		}

		User user = this.userService.getUserById(userId);
		if (user == null) {
			response.setResponseMessage("User not found, failed to fetch user orders");
			response.setSuccess(false);
			return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
		}

		List<Orders> orders = this.orderService.getOrdersByUser(user);
		response.setOrders(orders);
		response.setResponseMessage(CollectionUtils.isEmpty(orders) ? "No orders found" : "Orders fetched successful");
		response.setSuccess(!CollectionUtils.isEmpty(orders));
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	public ResponseEntity<OrderResponseDto> fetchSellerOrders(int sellerId) {
		LOG.info("Request received for fetching orders for sellerId={}", sellerId);
		OrderResponseDto response = new OrderResponseDto();

		if (sellerId == 0) {
			response.setResponseMessage("Seller Id missing");
			response.setSuccess(false);
			return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
		}

		User seller = this.userService.getUserById(sellerId);
		if (seller == null) {
			response.setResponseMessage("Seller not found, failed to fetch seller orders");
			response.setSuccess(false);
			return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
		}

		List<Orders> orders = this.orderService.getOrdersBySeller(seller);
		response.setOrders(orders);
		response.setResponseMessage(CollectionUtils.isEmpty(orders) ? "No orders found" : "Orders fetched successful");
		response.setSuccess(!CollectionUtils.isEmpty(orders));
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	public ResponseEntity<OrderResponseDto> fetchOrdersByOrderId(String orderId) {
		LOG.info("Request received for fetching orderId={}", orderId);
		OrderResponseDto response = new OrderResponseDto();

		if (orderId == null || orderId.isBlank()) {
			response.setResponseMessage("Order Id missing");
			response.setSuccess(false);
			return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
		}

		List<Orders> orders = this.orderService.getOrdersByOrderId(orderId);
		response.setOrders(orders);
		response.setResponseMessage(CollectionUtils.isEmpty(orders) ? "No orders found" : "Orders fetched successful");
		response.setSuccess(!CollectionUtils.isEmpty(orders));
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	public ResponseEntity<CommonApiResponse> updateOrderStatus(OrderStatusUpdateRequestDto request) {
		CommonApiResponse response = new CommonApiResponse();

		if (request == null || request.getOrderId() == null || request.getOrderId().isBlank()
				|| request.getStatus() == null || !VALID_ORDER_STATUSES.contains(request.getStatus())) {
			response.setResponseMessage("Invalid order status update request");
			response.setSuccess(false);
			return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
		}

		List<Orders> orders = this.orderService.getOrdersByOrderId(request.getOrderId());
		if (CollectionUtils.isEmpty(orders)) {
			response.setResponseMessage("Order not found");
			response.setSuccess(false);
			return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
		}

		Orders order = orders.get(0);
		if (request.getSellerId() != 0 && order.getProduct() != null && order.getProduct().getSeller() != null
				&& order.getProduct().getSeller().getId() != request.getSellerId()) {
			response.setResponseMessage("Unauthorized: only the seller can update this order");
			response.setSuccess(false);
			return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
		}

		order.setStatus(request.getStatus());
		this.orderService.updateOrder(order);

		response.setResponseMessage("Order status updated to " + request.getStatus());
		response.setSuccess(true);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	public void generateInvoicePdf(String orderId, HttpServletResponse httpResponse) throws IOException {
		List<Orders> orders = this.orderService.getOrdersByOrderId(orderId);
		if (CollectionUtils.isEmpty(orders)) {
			httpResponse.sendError(HttpStatus.NOT_FOUND.value(), "Order not found");
			return;
		}

		Orders order = orders.get(0);
		httpResponse.setContentType(MediaType.APPLICATION_PDF_VALUE);
		httpResponse.setHeader(HttpHeaders.CONTENT_DISPOSITION,
				"attachment; filename=\"invoice-" + order.getOrderId() + ".pdf\"");

		Document document = new Document(PageSize.A4, 40, 40, 40, 40);
		PdfWriter.getInstance(document, httpResponse.getOutputStream());
		document.open();

		Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, new Color(33, 37, 41));
		Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.GRAY);
		Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(33, 37, 41));
		Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.BLACK);

		Paragraph title = new Paragraph("SwapVista — Auction Order Invoice", titleFont);
		title.setAlignment(Element.ALIGN_LEFT);
		document.add(title);

		Paragraph sub = new Paragraph("Order ID: " + order.getOrderId() + "   |   Date: " + order.getOrderTime()
				+ "   |   Status: " + (order.getStatus() != null ? order.getStatus() : OrderStatus.PENDING_SHIPMENT.value()),
				subtitleFont);
		sub.setSpacingAfter(20);
		document.add(sub);

		User buyer = order.getUser();
		User seller = order.getProduct() != null ? order.getProduct().getSeller() : null;

		PdfPTable partiesTable = new PdfPTable(2);
		partiesTable.setWidthPercentage(100);
		partiesTable.setSpacingAfter(20);

		PdfPCell buyerCell = new PdfPCell();
		buyerCell.setPadding(10);
		buyerCell.addElement(new Paragraph("Buyer", sectionFont));
		buyerCell.addElement(new Paragraph(
				buyer != null ? buyer.getFirstName() + " " + buyer.getLastName() : "N/A", bodyFont));
		buyerCell.addElement(new Paragraph(buyer != null ? buyer.getEmailId() : "", bodyFont));
		if (buyer != null && buyer.getAddress() != null) {
			buyerCell.addElement(new Paragraph(
					buyer.getAddress().getStreet() + ", " + buyer.getAddress().getCity() + " - " + buyer.getAddress().getPincode(),
					bodyFont));
		}

		PdfPCell sellerCell = new PdfPCell();
		sellerCell.setPadding(10);
		sellerCell.addElement(new Paragraph("Seller", sectionFont));
		sellerCell.addElement(new Paragraph(
				seller != null ? seller.getFirstName() + " " + seller.getLastName() : "N/A", bodyFont));
		sellerCell.addElement(new Paragraph(seller != null ? seller.getEmailId() : "", bodyFont));

		partiesTable.addCell(buyerCell);
		partiesTable.addCell(sellerCell);
		document.add(partiesTable);

		PdfPTable itemTable = new PdfPTable(new float[] { 4f, 1.5f, 2.5f });
		itemTable.setWidthPercentage(100);
		itemTable.setSpacingAfter(20);

		for (String header : Arrays.asList("Product", "Quantity", "Winning Bid Amount")) {
			PdfPCell hCell = new PdfPCell(new Phrase(header, sectionFont));
			hCell.setBackgroundColor(new Color(233, 236, 239));
			hCell.setPadding(8);
			itemTable.addCell(hCell);
		}

		String productName = order.getProduct() != null ? order.getProduct().getName() : "Product";
		String amountStr = order.getProductOffer() != null
				? "INR " + order.getProductOffer().getAmount().toPlainString()
				: "N/A";

		PdfPCell pCell = new PdfPCell(new Phrase(productName, bodyFont));
		pCell.setPadding(8);
		itemTable.addCell(pCell);

		PdfPCell qCell = new PdfPCell(new Phrase(String.valueOf(order.getQuantity()), bodyFont));
		qCell.setPadding(8);
		itemTable.addCell(qCell);

		PdfPCell aCell = new PdfPCell(new Phrase(amountStr, bodyFont));
		aCell.setPadding(8);
		itemTable.addCell(aCell);

		document.add(itemTable);

		Paragraph footer = new Paragraph("Thank you for trading on SwapVista.", subtitleFont);
		footer.setAlignment(Element.ALIGN_CENTER);
		document.add(footer);

		document.close();
	}

}
