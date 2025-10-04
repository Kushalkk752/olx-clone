package com.olx.resale.app.service.integration;

import com.olx.resale.app.entity.Product;
import com.olx.resale.app.entity.User;
import com.olx.resale.app.entity.enums.Role;
import com.olx.resale.app.repository.ProductRepository;
import com.olx.resale.app.repository.UserRepository;
import com.olx.resale.app.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ProductServiceImplIntegrationTest {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImplIntegrationTest.class);

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    private Product product;
    private User user;

    @BeforeEach
    public void setUp() {
        productRepository.deleteAll();
        userRepository.deleteAll();

        user = new User();
        user.setName("Ajay");
        user.setEmail("ajay@gmail.com");
        user.setMobileNumber("9234567890");
        Set<Role> roles = new HashSet<>();
        roles.add(Role.SELLER);
        user.setRoles(roles);
        user.setCity("Bengaluru");
        user.setState("Karnataka");
        user.setCountry("India");
        user.setPincode("560001");
        userRepository.save(user);

        product = new Product();
        product.setProductName("Laptop");
        product.setProductPrice(1000.0);
        product.setProductLocation("Bengaluru");
        product.setLatitude(12.9716);
        product.setLongitude(77.5946);
        product.setStatus("Available");
        product.setMfgDate(new Date());
        product.setExpiryDate(new Date());
        product.setPostingDate(new Date());
        product.setOwner("Ajay");
        product.setDescription("A gaming laptop");
        product.setColor("Black");
        product.setCategory("Electronics");
        product.setSubcategory("Computers");
        product.setDiscountPrice(10.1);
    }

    @Test
    public void testSaveProduct() {
        log.info("Starting testSaveProduct");
        Product savedProduct = productService.saveProduct(user.getId(), product);

        assertNotNull(savedProduct);
        assertEquals("Laptop", savedProduct.getProductName());
        assertEquals("Bengaluru", savedProduct.getProductLocation());
        assertEquals("Available", savedProduct.getStatus());
        assertEquals("Black", savedProduct.getColor());
        assertEquals("Electronics", savedProduct.getCategory());
        assertEquals("Computers", savedProduct.getSubcategory());
        assertEquals(user.getId(), savedProduct.getCustomerId());
        assertEquals(user.getName(), savedProduct.getCustomerName());
        log.info("testSaveProduct completed");
    }


    @Test
    public void testGetProductById() {
        log.info("Starting testGetProductById");
        Product savedProduct = productService.saveProduct(user.getId(), product);

        Optional<Product> retrievedProduct = productService.getProductById(savedProduct.getId());

        assertTrue(retrievedProduct.isPresent());
        assertEquals("Laptop", retrievedProduct.get().getProductName());
        assertEquals("Bengaluru", retrievedProduct.get().getProductLocation());
        assertEquals("Available", retrievedProduct.get().getStatus());
        assertEquals("Black", retrievedProduct.get().getColor());
        assertEquals("Electronics", retrievedProduct.get().getCategory());
        assertEquals("Computers", retrievedProduct.get().getSubcategory());
        log.info("testGetProductById completed");
    }

    @Test
    public void testGetAllProducts() {
        log.info("Starting testGetAllProducts");
        productService.saveProduct(user.getId(), product);
        List<Product> allProducts = productService.getAllProducts();

        assertNotNull(allProducts);
        assertEquals(1, allProducts.size());
        log.info("testGetAllProducts completed");
    }

}
