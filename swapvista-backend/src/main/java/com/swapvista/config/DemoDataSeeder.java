package com.swapvista.config;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.swapvista.dao.AddressDao;
import com.swapvista.dao.CategoryDao;
import com.swapvista.dao.ProductDao;
import com.swapvista.dao.ProductOfferDao;
import com.swapvista.dao.UserDao;
import com.swapvista.entity.Address;
import com.swapvista.entity.Category;
import com.swapvista.entity.Product;
import com.swapvista.entity.ProductOffer;
import com.swapvista.entity.User;
import com.swapvista.utility.Constants.CategoryStatus;
import com.swapvista.utility.Constants.ProductOfferStatus;
import com.swapvista.utility.Constants.ProductStatus;
import com.swapvista.utility.Constants.UserRole;
import com.swapvista.utility.Constants.UserStatus;

@Component
@Order(2)
public class DemoDataSeeder implements CommandLineRunner {

	private static final Logger LOG = LoggerFactory.getLogger(DemoDataSeeder.class);

	@Value("${com.swapvista.demo.seed:true}")
	private boolean seedEnabled;

	@Autowired
	private UserDao userDao;

	@Autowired
	private AddressDao addressDao;

	@Autowired
	private CategoryDao categoryDao;

	@Autowired
	private ProductDao productDao;

	@Autowired
	private ProductOfferDao productOfferDao;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Override
	public void run(String... args) {
		if (!seedEnabled) {
			return;
		}
		if (categoryDao.count() > 0 || productDao.count() > 0) {
			LOG.debug("Demo data already present; skipping seeding.");
			return;
		}

		LOG.info("Seeding SwapVista demo catalog and sample users...");

		User buyer = ensureCustomer("Alex", "Mercer", "alex.buyer@demo.com", "9876543210",
				"221B Baker Street", "Bengaluru", 560001, new BigDecimal("50000.00"));
		User seller = ensureCustomer("Maya", "Lin", "maya.seller@demo.com", "9876543211",
				"42 MG Road", "Pune", 411001, new BigDecimal("25000.00"));

		Category electronics = createCategory("Electronics", "Cameras, audio gear, laptops, and smart devices");
		Category collectibles = createCategory("Collectibles", "Vintage items, limited editions, and memorabilia");
		Category watches = createCategory("Watches & Accessories", "Mechanical watches and luxury accessories");
		Category studio = createCategory("Home & Studio", "Ergonomic desk gear, lighting, and studio equipment");

		long now = System.currentTimeMillis();

		Product p1 = createProduct("Sony Alpha A7 III Mirrorless Camera",
				"Full-frame 24.2MP mirrorless body with 28-70mm kit lens, shutter count under 4,500.",
				new BigDecimal("42000"), 1, now + Duration.ofHours(6).toMillis(), electronics, seller);

		Product p2 = createProduct("Seiko Presage Cocktail Time Automatic",
				"Japanese mechanical dress watch with sunburst ice-blue dial and exhibition caseback.",
				new BigDecimal("18500"), 1, now + Duration.ofDays(2).toMillis(), watches, seller);

		Product p3 = createProduct("Keychron Q1 Pro Mechanical Keyboard",
				"CNC aluminum wireless custom mechanical keyboard with lubed tactile switches.",
				new BigDecimal("8500"), 1, now + Duration.ofDays(3).toMillis(), studio, seller);

		createProduct("First Edition Vintage Polaroid SX-70",
				"Restored folding SLR instant film camera in brushed chrome and tan leather.",
				new BigDecimal("12000"), 1, now + Duration.ofDays(4).toMillis(), collectibles, seller);

		createProduct("Bose QuietComfort Ultra Headphones",
				"Spatial audio ANC wireless headphones in matte black, includes hard travel case.",
				new BigDecimal("15000"), 1, now + Duration.ofDays(5).toMillis(), electronics, seller);

		createProduct("Herman Miller Sayl Ergonomic Chair",
				"Suspension-back studio task chair with adjustable lumbar support and armrests.",
				new BigDecimal("22000"), 1, now + Duration.ofDays(6).toMillis(), studio, seller);

		createOffer(p1, buyer, new BigDecimal("43500"), now - Duration.ofMinutes(45).toMillis());
		createOffer(p2, buyer, new BigDecimal("19200"), now - Duration.ofMinutes(20).toMillis());
		createOffer(p3, buyer, new BigDecimal("9000"), now - Duration.ofMinutes(10).toMillis());

		LOG.info("Seeded {} categories, {} products, and sample bids.", categoryDao.count(), productDao.count());
	}

	private User ensureCustomer(String firstName, String lastName, String email, String phone,
			String street, String city, int pincode, BigDecimal wallet) {
		User existing = userDao.findByEmailIdAndStatus(email, UserStatus.ACTIVE.value());
		if (existing != null) {
			return existing;
		}
		Address addr = new Address();
		addr.setStreet(street);
		addr.setCity(city);
		addr.setPincode(pincode);
		addr = addressDao.save(addr);

		User user = new User();
		user.setFirstName(firstName);
		user.setLastName(lastName);
		user.setEmailId(email);
		user.setPassword(passwordEncoder.encode("123456"));
		user.setPhoneNo(phone);
		user.setRole(UserRole.ROLE_CUSTOMER.value());
		user.setStatus(UserStatus.ACTIVE.value());
		user.setWalletAmount(wallet);
		user.setAddress(addr);
		return userDao.save(user);
	}

	private Category createCategory(String name, String description) {
		Category cat = new Category();
		cat.setName(name);
		cat.setDescription(description);
		cat.setStatus(CategoryStatus.ACTIVE.value());
		return categoryDao.save(cat);
	}

	private Product createProduct(String name, String description, BigDecimal price, int qty,
			long endEpochMillis, Category category, User seller) {
		Product product = new Product();
		product.setName(name);
		product.setDescription(description);
		product.setPrice(price);
		product.setQuantity(qty);
		product.setEndDate(String.valueOf(endEpochMillis));
		product.setStatus(ProductStatus.AVAILABLE.value());
		product.setCategory(category);
		product.setSeller(seller);
		return productDao.save(product);
	}

	private void createOffer(Product product, User user, BigDecimal amount, long epochMillis) {
		ProductOffer offer = new ProductOffer();
		offer.setProduct(product);
		offer.setUser(user);
		offer.setAmount(amount);
		offer.setDateTime(String.valueOf(epochMillis));
		offer.setStatus(ProductOfferStatus.ACTIVE.value());
		productOfferDao.saveAll(List.of(offer));
	}

}
