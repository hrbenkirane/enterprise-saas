package com.enterprise.inventory.infrastructure.config;

import com.enterprise.inventory.domain.model.Category;
import com.enterprise.inventory.domain.model.Product;
import com.enterprise.inventory.domain.model.Supplier;
import com.enterprise.inventory.domain.model.User;
import com.enterprise.inventory.domain.port.out.CategoryRepository;
import com.enterprise.inventory.domain.port.out.ProductRepository;
import com.enterprise.inventory.domain.port.out.SupplierRepository;
import com.enterprise.inventory.domain.port.out.UserRepository;
import com.enterprise.inventory.infrastructure.security.PasswordHasher;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.logging.Logger;

@ApplicationScoped
public class DataInitializer {

    private static final Logger LOG = Logger.getLogger(DataInitializer.class.getName());

    @Inject
    private UserRepository userRepository;

    @Inject
    private CategoryRepository categoryRepository;

    @Inject
    private SupplierRepository supplierRepository;

    @Inject
    private ProductRepository productRepository;

    @Inject
    private PasswordHasher passwordHasher;

    @Transactional
    public void init(@Observes @Initialized(ApplicationScoped.class) Object event) {
        LOG.info("Initializing sample data...");

        if (userRepository.existsByUsername("admin")) {
            LOG.info("Data already initialized, skipping.");
            return;
        }

        // Create admin user
        String adminPassword = passwordHasher.hash("admin123");
        User admin = new User("admin", "admin@enterprise.com", adminPassword, User.Role.ADMIN);
        userRepository.save(admin);

        // Create regular user
        String userPassword = passwordHasher.hash("user123");
        User user = new User("user", "user@enterprise.com", userPassword, User.Role.USER);
        userRepository.save(user);

        // Create viewer
        String viewerPassword = passwordHasher.hash("viewer123");
        User viewer = new User("viewer", "viewer@enterprise.com", viewerPassword, User.Role.VIEWER);
        userRepository.save(viewer);

        // Create categories
        Category electronics = categoryRepository.save(new Category("Electronics", "Electronic devices and components"));
        Category furniture = categoryRepository.save(new Category("Furniture", "Office and home furniture"));
        Category clothing = categoryRepository.save(new Category("Clothing", "Apparel and accessories"));
        Category tools = categoryRepository.save(new Category("Tools", "Hardware tools and equipment"));

        // Create suppliers
        Supplier techCorp = supplierRepository.save(new Supplier(
                "TechCorp Inc.", "John Smith", "john@techcorp.com", "+1-555-0101", "123 Tech Blvd, San Jose, CA"));
        Supplier furniturePlus = supplierRepository.save(new Supplier(
                "FurniturePlus", "Jane Doe", "jane@furnitureplus.com", "+1-555-0102", "456 Design Ave, Portland, OR"));
        Supplier globalSupply = supplierRepository.save(new Supplier(
                "Global Supply Co.", "Bob Wilson", "bob@globalsupply.com", "+1-555-0103", "789 Trade St, Chicago, IL"));

        // Create products
        createProduct("Wireless Mouse", "Ergonomic wireless mouse with USB receiver", "ELEC-001", new BigDecimal("29.99"), 150, electronics, techCorp);
        createProduct("Mechanical Keyboard", "RGB mechanical keyboard with Cherry MX switches", "ELEC-002", new BigDecimal("89.99"), 75, electronics, techCorp);
        createProduct("USB-C Hub", "7-in-1 USB-C hub with HDMI and ethernet", "ELEC-003", new BigDecimal("49.99"), 200, electronics, techCorp);
        createProduct("Monitor Stand", "Adjustable monitor stand with cable management", "ELEC-004", new BigDecimal("39.99"), 5, electronics, globalSupply);
        createProduct("Standing Desk", "Electric height-adjustable standing desk", "FURN-001", new BigDecimal("599.99"), 30, furniture, furniturePlus);
        createProduct("Ergonomic Chair", "Mesh back ergonomic office chair", "FURN-002", new BigDecimal("349.99"), 45, furniture, furniturePlus);
        createProduct("Filing Cabinet", "3-drawer metal filing cabinet", "FURN-003", new BigDecimal("129.99"), 0, furniture, globalSupply);
        createProduct("Bookshelf", "5-tier wooden bookshelf", "FURN-004", new BigDecimal("89.99"), 8, furniture, furniturePlus);
        createProduct("Work Polo Shirt", "Cotton blend polo shirt with company logo", "CLTH-001", new BigDecimal("24.99"), 500, clothing, globalSupply);
        createProduct("Safety Vest", "High visibility safety vest", "CLTH-002", new BigDecimal("14.99"), 250, clothing, globalSupply);

        LOG.info("Sample data initialized successfully.");
    }

    private void createProduct(String name, String description, String sku, BigDecimal price,
                                int quantity, Category category, Supplier supplier) {
        Product product = new Product(name, description, sku, price, quantity);
        product.setCategory(category);
        product.setSupplier(supplier);
        productRepository.save(product);
    }
}
