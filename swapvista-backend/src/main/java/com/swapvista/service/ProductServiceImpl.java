package com.swapvista.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.swapvista.dao.ProductDao;
import com.swapvista.entity.Category;
import com.swapvista.entity.Product;
import com.swapvista.entity.User;

import jakarta.persistence.criteria.Predicate;

@Service
public class ProductServiceImpl implements ProductService {

	@Autowired
	private ProductDao productDao;

	@Override
	public Product addProduct(Product product) {
		return productDao.save(product);
	}

	@Override
	public Product updateProduct(Product product) {
		return productDao.save(product);
	}

	@Override
	public Product getProductById(int productId) {

		Optional<Product> optionalProduct = productDao.findById(productId);

		if (optionalProduct.isPresent()) {
			return optionalProduct.get();
		} else {
			return null;
		}

	}

	@Override
	public List<Product> getAllProductByStatusIn(List<String> status) {
		return this.productDao.findByStatusIn(status);
	}

	@Override
	public Long countByStatusIn(List<String> status) {
		return this.productDao.countByStatusIn(status);
	}

	@Override
	public Long countByStatusInAndSeller(List<String> status, User seller) {
		return this.productDao.countByStatusInAndSeller(status, seller);
	}

	@Override
	public List<Product> getAllProductBySellerAndStatusIn(User Seller, List<String> status) {
		return this.productDao.findBySellerAndStatusIn(Seller, status);
	}

	@Override
	public List<Product> getAllProductBySellerAndCategoryAndStatusIn(User seller, Category category,
			List<String> status) {
		return this.productDao.findBySellerAndCategoryAndAndStatusIn(seller, category, status);
	}

	@Override
	public List<Product> updateAllProduct(List<Product> products) {
		return this.productDao.saveAll(products);
	}

	@Override
	public List<Product> getAllProductByCategoryAndStatusIn(Category category, List<String> status) {
		return this.productDao.findByCategoryAndStatusIn(category, status);
	}

	@Override
	public List<Product> searchProductNameAndStatusIn(String productName, List<String> status) {

		return this.productDao.findByNameContainingIgnoreCaseAndStatusIn(productName, status);
	}

	@Override
	public List<Product> searchProductNameAndSellerAndStatusIn(String productName, User seller, List<String> status) {
		return this.productDao.findByNameContainingIgnoreCaseAndSellerAndStatusIn(productName, seller, status);
	}

	@Override
	public List<Product> findByStatusInAndEndDateBetween(List<String> status, String startTime, String endTime) {
		return this.productDao.findByStatusInAndEndDateBetween(status, startTime, endTime);
	}

	@Override
	public List<Product> findByStatusInAndEndDateLessThanEqual(List<String> status, String endTime) {
		return this.productDao.findByStatusInAndEndDateLessThanEqual(status, endTime);
	}

	@Override
	public Page<Product> browseProducts(String status, Integer categoryId, String search,
			BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
		Specification<Product> spec = (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (status != null && !status.isBlank()) {
				predicates.add(cb.equal(root.get("status"), status));
			}
			if (categoryId != null && categoryId > 0) {
				predicates.add(cb.equal(root.get("category").get("id"), categoryId));
			}
			if (search != null && !search.isBlank()) {
				String pattern = "%" + search.trim().toLowerCase() + "%";
				predicates.add(cb.or(
						cb.like(cb.lower(root.get("name")), pattern),
						cb.like(cb.lower(root.get("description")), pattern)));
			}
			if (minPrice != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
			}
			if (maxPrice != null) {
				predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
			}

			return cb.and(predicates.toArray(new Predicate[0]));
		};
		return this.productDao.findAll(spec, pageable);
	}

}
