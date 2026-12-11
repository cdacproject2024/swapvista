package com.swapvista.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.swapvista.dto.CommonApiResponse;
import com.swapvista.dto.ProductAddRequest;
import com.swapvista.dto.ProductDetailUpdateRequest;
import com.swapvista.dto.ProductPageResponseDto;
import com.swapvista.dto.ProductResponseDto;
import com.swapvista.resource.ProductResource;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("api/product")
public class ProductController {

	@Autowired
	private ProductResource productResource;

	@PostMapping("add")
	@Operation(summary = "Api to add product")
	public ResponseEntity<CommonApiResponse> addProduct(ProductAddRequest productDto) {
		return this.productResource.addProduct(productDto);
	}

	@PutMapping("update/detail")
	@Operation(summary = "Api to update product details")
	public ResponseEntity<CommonApiResponse> updateProductDetails(@RequestBody ProductDetailUpdateRequest request) {
		System.out.println(request);
		return this.productResource.updateProductDetail(request);
	}

	@PutMapping("update/image")
	@Operation(summary = "Api to update product images")
	public ResponseEntity<CommonApiResponse> updateProductDetails(ProductAddRequest request) {
		return this.productResource.updateProductImage(request);
	}

	@DeleteMapping("delete")
	@Operation(summary = "Api to delete product")
	public ResponseEntity<CommonApiResponse> deleteProduct(@RequestParam("productId") int productId,
			@RequestParam("sellerId") int sellerId) {
		return this.productResource.deleteProduct(productId, sellerId);
	}

	@GetMapping("fetch")
	@Operation(summary = "Api to fetch product by Id")
	public ResponseEntity<ProductResponseDto> fetchProductById(@RequestParam(name = "productId") int productId) {
		return this.productResource.fetchProductById(productId);
	}

	@GetMapping("fetch/all")
	@Operation(summary = "Api to fetch all active product")
	public ResponseEntity<ProductResponseDto> fetchAllProduct(@RequestParam(name = "status") String status) {
		return this.productResource.fetchAllProducts(status);
	}

	@GetMapping("fetch/seller-wise")
	@Operation(summary = "Api to fetch all seller active product")
	public ResponseEntity<ProductResponseDto> fetchAllSellerProduct(@RequestParam(name = "sellerId") int sellerId, @RequestParam(name = "status") String status) {
		return this.productResource.fetchAllSellerProducts(sellerId, status);
	}

	@GetMapping("fetch/seller-wise/category-wise")
	@Operation(summary = "Api to fetch all seller active product")
	public ResponseEntity<ProductResponseDto> fetchAllSellerProductAndCategory(
			@RequestParam(name = "sellerId") int sellerId, @RequestParam(name = "categoryId") int categoryId, @RequestParam(name = "status") String status) {
		return this.productResource.fetchAllSellerProductsWithCategory(sellerId, categoryId, status);
	}

	@GetMapping("search")
	@Operation(summary = "Api to search the products by name")
	public ResponseEntity<ProductResponseDto> searchProductsByName(
			@RequestParam(name = "productName") String productName) {
		return this.productResource.searchProductByName(productName);
	}

	@GetMapping("search/seller-wise")
	@Operation(summary = "Api to search the seller products by name")
	public ResponseEntity<ProductResponseDto> searchSellerProductsByName(
			@RequestParam(name = "productName") String productName, @RequestParam(name = "sellerId") int sellerId) {
		return this.productResource.searchSellerProductsByName(productName, sellerId);
	}

	@GetMapping("fetch/category-wise")
	@Operation(summary = "Api to fetch all products by category")
	public ResponseEntity<ProductResponseDto> fetchAllProductsByCategory(
			@RequestParam(name = "categoryId") int categoryId) {
		return this.productResource.fetchAllProductsByCategory(categoryId);
	}

	@GetMapping("browse")
	@Operation(summary = "Api to browse products with pagination, filtering, and sorting")
	public ResponseEntity<ProductPageResponseDto> browseProducts(
			@RequestParam(name = "page", defaultValue = "0") int page,
			@RequestParam(name = "size", defaultValue = "8") int size,
			@RequestParam(name = "sortBy", defaultValue = "id") String sortBy,
			@RequestParam(name = "sortDir", defaultValue = "desc") String sortDir,
			@RequestParam(name = "categoryId", required = false) Integer categoryId,
			@RequestParam(name = "status", defaultValue = "Available") String status,
			@RequestParam(name = "search", required = false) String search,
			@RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
			@RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice) {
		return this.productResource.browseProducts(
				page, size, sortBy, sortDir, categoryId, status, search, minPrice, maxPrice);
	}

	@GetMapping(value = "/{productImageName}", produces = "image/*")
	public void fetchProductImage(@PathVariable("productImageName") String productImageName, HttpServletResponse resp) {

		this.productResource.fetchProductImage(productImageName, resp);

	}

}
