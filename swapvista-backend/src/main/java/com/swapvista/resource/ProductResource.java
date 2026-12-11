package com.swapvista.resource;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.FileCopyUtils;

import com.swapvista.dto.CommonApiResponse;
import com.swapvista.dto.ProductAddRequest;
import com.swapvista.dto.ProductDetailUpdateRequest;
import com.swapvista.dto.ProductPageResponseDto;
import com.swapvista.dto.ProductResponseDto;
import com.swapvista.entity.Category;
import com.swapvista.entity.Product;
import com.swapvista.entity.User;
import com.swapvista.exception.ProductSaveFailedException;
import com.swapvista.service.CategoryService;
import com.swapvista.service.ProductService;
import com.swapvista.service.StorageService;
import com.swapvista.service.UserService;
import com.swapvista.utility.Constants.ProductStatus;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;

@Component
@Transactional
public class ProductResource {

	private final Logger LOG = LoggerFactory.getLogger(ProductResource.class);

	@Autowired
	private ProductService productService;

	@Autowired
	private CategoryService categoryService;

	@Autowired
	private UserService userService;

	@Autowired
	private StorageService storageService;

	public ResponseEntity<CommonApiResponse> addProduct(ProductAddRequest productDto) {

		LOG.info("request received for Product add");

		CommonApiResponse response = new CommonApiResponse();

		if (productDto == null || productDto.getCategoryId() == 0 || productDto.getSellerId() == 0) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Product product = ProductAddRequest.toEntity(productDto);
		product.setStatus(ProductStatus.AVAILABLE.value());

		User seller = this.userService.getUserById(productDto.getSellerId());

		if (seller == null) {
			response.setResponseMessage("Seller not found");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}

		Category category = this.categoryService.getCategoryById(productDto.getCategoryId());

		if (category == null) {
			response.setResponseMessage("Category not found");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}

		product.setSeller(seller);
		product.setCategory(category);

		// store product image in Image Folder and give name to store in database
		String productImageName1 = storageService.store(productDto.getImage1());
		String productImageName2 = storageService.store(productDto.getImage2());
		String productImageName3 = storageService.store(productDto.getImage3());

		product.setImage1(productImageName1);
		product.setImage2(productImageName2);
		product.setImage3(productImageName3);

		Product savedProduct = this.productService.addProduct(product);

		if (savedProduct == null) {
			throw new ProductSaveFailedException("Failed to save the Product");
		}

		response.setResponseMessage("Product added successful");
		response.setSuccess(true);

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);

	}

	public ResponseEntity<CommonApiResponse> updateProductDetail(ProductDetailUpdateRequest request) {

		LOG.info("request received for update product");

		CommonApiResponse response = new CommonApiResponse();

		if (request == null) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Product product = this.productService.getProductById(request.getId());

		if (product == null) {
			response.setResponseMessage("product not found");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}

		// it will update the category if changed
		if (request.getCategoryId() != 0 && product.getCategory().getId() != request.getCategoryId()) {
			Category category = this.categoryService.getCategoryById(request.getCategoryId());
			product.setCategory(category);
		}

		if (Long.parseLong(request.getEndDate()) < Long.parseLong(product.getEndDate())) {
			response.setResponseMessage("You can only Extend the Expiry Date");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}

		product.setDescription(request.getDescription());
		product.setName(request.getName());
		// product.setPrice(request.getPrice()); // price we will not udpate, because
		// buyer has bidden on this considering the actual price
		product.setQuantity(request.getQuantity());
		product.setEndDate(request.getEndDate());
		product.setStatus(ProductStatus.AVAILABLE.value());

		Product updatedProduct = this.productService.updateProduct(product);

		if (updatedProduct == null) {
			throw new ProductSaveFailedException("Failed to update the Product details");
		}

		response.setResponseMessage("Product updated successful!!!");
		response.setSuccess(true);

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);
	}

	public ResponseEntity<CommonApiResponse> updateProductImage(ProductAddRequest request) {

		LOG.info("request received for update product images");

		CommonApiResponse response = new CommonApiResponse();

		if (request == null || request.getId() == 0) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		if (request.getImage1() == null || request.getImage2() == null || request.getImage3() == null) {
			response.setResponseMessage("Image not selected");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Product product = this.productService.getProductById(request.getId());

		String existingImage1 = product.getImage1();
		String existingImage2 = product.getImage2();
		String existingImage3 = product.getImage3();

		// store updated product image in Image Folder and give name to store in
		// database
		String productImageName1 = storageService.store(request.getImage1());
		String productImageName2 = storageService.store(request.getImage2());
		String productImageName3 = storageService.store(request.getImage3());

		product.setImage1(productImageName1);
		product.setImage2(productImageName2);
		product.setImage3(productImageName3);

		Product updatedProduct = this.productService.addProduct(product);

		if (updatedProduct == null) {
			throw new ProductSaveFailedException("Failed to update the Product image");
		}

		// deleting the existing image from the folder
		try {
			this.storageService.delete(existingImage1);
			this.storageService.delete(existingImage2);
			this.storageService.delete(existingImage3);

		} catch (Exception e) {
			LOG.error("Exception Caught: " + e.getMessage());

			throw new ProductSaveFailedException("Failed to update the Product image");
		}

		response.setResponseMessage("Product Image Updated Successful");
		response.setSuccess(true);

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);

	}

	// we can only delete the product, whose status is Available --> means which
	// available on Website for Bidding
	// but if it is SOLD, UNSOLD or Already Deactivated then we'll not delete that
	public ResponseEntity<CommonApiResponse> deleteProduct(int productId, int sellerId) {

		LOG.info("request received for deleting the product");

		CommonApiResponse response = new CommonApiResponse();

		if (productId == 0 || sellerId == 0) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.BAD_REQUEST);
		}

		Product product = this.productService.getProductById(productId);

		if (product == null) {
			response.setResponseMessage("product not found, failed to delete the product");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}

		if (product.getSeller().getId() != sellerId) {
			response.setResponseMessage("Product not owned by Seller, Can't Delete");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}

		if (!product.getStatus().equals(ProductStatus.AVAILABLE.value())) {
			response.setResponseMessage("Product Not Avaibale for Sell, Can't Delete product");
			response.setSuccess(false);

			return new ResponseEntity<CommonApiResponse>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}

		product.setStatus(ProductStatus.DEACTIVATED.value());

		Product deletedProduct = this.productService.updateProduct(product);

		if (deletedProduct == null) {
			throw new ProductSaveFailedException("Failed to delete the Product");
		}

		response.setResponseMessage("Product Deleted Successful");
		response.setSuccess(true);

		return new ResponseEntity<CommonApiResponse>(response, HttpStatus.OK);

	}

	public ResponseEntity<ProductResponseDto> fetchAllProducts(String status) {

		LOG.info("request received for fetching all the products");

		ProductResponseDto response = new ProductResponseDto();

		List<String> statuses = null;

		if (StringUtils.isEmpty(status)) {
			statuses = Arrays.asList(ProductStatus.AVAILABLE.value(), ProductStatus.SOLD.value(),
					ProductStatus.UNSOLD.value(), ProductStatus.DEACTIVATED.value());
		} else {
			statuses = Arrays.asList(status);
		}

		List<Product> products = this.productService.getAllProductByStatusIn(statuses);

		if (CollectionUtils.isEmpty(products)) {
			response.setResponseMessage("No products found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
		}

		response.setProducts(products);
		response.setResponseMessage("Product fetched success");
		response.setSuccess(true);

		return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<ProductResponseDto> fetchAllSellerProducts(int sellerId, String status) {

		LOG.info("request received for fetching all the Seller products");

		ProductResponseDto response = new ProductResponseDto();

		if (sellerId == 0) {
			response.setResponseMessage("Seller not found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		User seller = this.userService.getUserById(sellerId);

		if (seller == null) {
			response.setResponseMessage("Seller not found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		List<String> statuses = null;

		if (StringUtils.isEmpty(status)) {
			statuses = Arrays.asList(ProductStatus.AVAILABLE.value(), ProductStatus.SOLD.value(),
					ProductStatus.UNSOLD.value(), ProductStatus.DEACTIVATED.value());
		} else {
			statuses = Arrays.asList(status);
		}

		List<Product> products = this.productService.getAllProductBySellerAndStatusIn(seller, statuses);

		if (CollectionUtils.isEmpty(products)) {
			response.setResponseMessage("No products found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
		}

		response.setProducts(products);
		response.setResponseMessage("Product fetched success");
		response.setSuccess(true);

		return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<ProductResponseDto> searchProductByName(String productName) {

		LOG.info("request received for searching the products");

		ProductResponseDto response = new ProductResponseDto();

		if (productName == null) {
			response.setResponseMessage("missing input, product name");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		List<Product> products = this.productService.searchProductNameAndStatusIn(productName,
				Arrays.asList(ProductStatus.AVAILABLE.value()));

		if (CollectionUtils.isEmpty(products)) {
			response.setResponseMessage("No products found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
		}

		response.setProducts(products);
		response.setResponseMessage("Product fetched success");
		response.setSuccess(true);

		return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<ProductResponseDto> searchSellerProductsByName(String productName, int sellerId) {

		LOG.info("request received for searching the seller products");

		ProductResponseDto response = new ProductResponseDto();

		if (productName == null || sellerId == 0) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		User seller = this.userService.getUserById(sellerId);

		if (seller == null) {
			response.setResponseMessage("seller not found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		List<Product> products = this.productService.searchProductNameAndSellerAndStatusIn(productName, seller,
				Arrays.asList(ProductStatus.AVAILABLE.value()));

		if (CollectionUtils.isEmpty(products)) {
			response.setResponseMessage("No products found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
		}

		response.setProducts(products);
		response.setResponseMessage("Product fetched success");
		response.setSuccess(true);

		return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<ProductResponseDto> fetchAllProductsByCategory(int categoryId) {

		LOG.info("request received for fetching all the products by category");

		ProductResponseDto response = new ProductResponseDto();

		if (categoryId == 0) {
			response.setResponseMessage("category id missing");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		Category category = this.categoryService.getCategoryById(categoryId);

		if (category == null) {
			response.setResponseMessage("category not found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		List<Product> products = this.productService.getAllProductByCategoryAndStatusIn(category,
				Arrays.asList(ProductStatus.AVAILABLE.value()));

		if (CollectionUtils.isEmpty(products)) {
			response.setResponseMessage("No products found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
		}

		response.setProducts(products);
		response.setResponseMessage("Product fetched success");
		response.setSuccess(true);

		return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
	}

	public ResponseEntity<ProductResponseDto> fetchProductById(int productId) {

		LOG.info("request received for searching the seller products");

		ProductResponseDto response = new ProductResponseDto();

		if (productId == 0) {
			response.setResponseMessage("missing product id");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		Product product = this.productService.getProductById(productId);

		if (product == null) {
			response.setResponseMessage("Product not found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		response.setProducts(Arrays.asList(product));
		response.setResponseMessage("Product fetched success");
		response.setSuccess(true);

		return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
	}

	public void fetchProductImage(String productImageName, HttpServletResponse resp) {
		Resource resource = storageService.load(productImageName);
		if (resource != null) {
			try (InputStream in = resource.getInputStream()) {
				ServletOutputStream out = resp.getOutputStream();
				FileCopyUtils.copy(in, out);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	public ResponseEntity<ProductResponseDto> fetchAllSellerProductsWithCategory(int sellerId, int categoryId,
			String status) {

		LOG.info("request received for fetching all the Seller products category wise");

		ProductResponseDto response = new ProductResponseDto();

		if (sellerId == 0 || categoryId == 0) {
			response.setResponseMessage("missing input");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		User seller = this.userService.getUserById(sellerId);

		if (seller == null) {
			response.setResponseMessage("Seller not found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		Category category = this.categoryService.getCategoryById(categoryId);

		if (category == null) {
			response.setResponseMessage("category not found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.BAD_REQUEST);
		}

		List<String> statuses = null;

		if (StringUtils.isEmpty(status)) {
			statuses = Arrays.asList(ProductStatus.AVAILABLE.value(), ProductStatus.SOLD.value(),
					ProductStatus.UNSOLD.value(), ProductStatus.DEACTIVATED.value());
		} else {
			statuses = Arrays.asList(status);
		}

		List<Product> products = this.productService.getAllProductBySellerAndCategoryAndStatusIn(seller, category,
				statuses);

		if (CollectionUtils.isEmpty(products)) {
			response.setResponseMessage("No products found");
			response.setSuccess(false);

			return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
		}

		response.setProducts(products);
		response.setResponseMessage("Product fetched success");
		response.setSuccess(true);

		return new ResponseEntity<ProductResponseDto>(response, HttpStatus.OK);
	}

	private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "price", "endDate", "name");

	public ResponseEntity<ProductPageResponseDto> browseProducts(int page, int size, String sortBy, String sortDir,
			Integer categoryId, String status, String search, BigDecimal minPrice, BigDecimal maxPrice) {
		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 50);
		String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "id";
		Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
		Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(direction, safeSortBy));

		Page<Product> productPage = this.productService.browseProducts(
				status, categoryId, search, minPrice, maxPrice, pageable);

		ProductPageResponseDto response = new ProductPageResponseDto();
		response.setProducts(productPage.getContent());
		response.setCurrentPage(productPage.getNumber());
		response.setTotalPages(productPage.getTotalPages());
		response.setTotalElements(productPage.getTotalElements());
		response.setPageSize(productPage.getSize());
		response.setHasNext(productPage.hasNext());
		response.setHasPrevious(productPage.hasPrevious());
		response.setResponseMessage(productPage.isEmpty() ? "No products found" : "Products fetched successfully");
		response.setSuccess(true);

		return new ResponseEntity<>(response, HttpStatus.OK);
	}

}
