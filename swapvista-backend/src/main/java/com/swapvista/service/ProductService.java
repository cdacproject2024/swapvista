package com.swapvista.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.swapvista.entity.Category;
import com.swapvista.entity.Product;
import com.swapvista.entity.User;

public interface ProductService {

	Product addProduct(Product product);

	Product updateProduct(Product product);

	Product getProductById(int productId);

	Long countByStatusIn(List<String> status);

	Long countByStatusInAndSeller(List<String> status, User seller);

	List<Product> getAllProductByStatusIn(List<String> status);

	List<Product> getAllProductBySellerAndStatusIn(User Seller, List<String> status);

	List<Product> getAllProductByCategoryAndStatusIn(Category category, List<String> status);

	List<Product> getAllProductBySellerAndCategoryAndStatusIn(User seller, Category category, List<String> status);

	List<Product> updateAllProduct(List<Product> products);

	List<Product> searchProductNameAndStatusIn(String productName, List<String> status);

	List<Product> searchProductNameAndSellerAndStatusIn(String productName, User seller, List<String> status);

	List<Product> findByStatusInAndEndDateBetween(List<String> asList, String startTime, String endTime);

	List<Product> findByStatusInAndEndDateLessThanEqual(List<String> status, String endTime);

	Page<Product> browseProducts(String status, Integer categoryId, String search,
			BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

}
