package com.codewalnut.search.seed;

import com.codewalnut.search.model.Category;
import com.codewalnut.search.model.Product;
import com.codewalnut.search.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class ProductSeeder implements CommandLineRunner {

    private static final Category[] CATEGORIES = Category.values();
    private final ProductRepository productRepository;
    private final JdbcTemplate jdbcTemplate;
    private final int generatedCount;

    public ProductSeeder(
            ProductRepository productRepository,
            JdbcTemplate jdbcTemplate,
            @Value("${app.seed.generated-count:5000}") int generatedCount
    ) {
        this.productRepository = productRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.generatedCount = generatedCount;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }

        List<Product> rows = new ArrayList<>(7 + generatedCount);
        rows.add(fixture("FIX-001", "Alpha Drill", Category.TOOLS, 10000, true));
        rows.add(fixture("FIX-002", "Alpha Drill", Category.TOOLS, 12000, true));
        rows.add(fixture("FIX-003", "Alpha Driver", Category.TOOLS, 8500, true));
        rows.add(fixture("FIX-004", "Alpha Hidden", Category.TOOLS, 9900, false));
        rows.add(fixture("FIX-005", "A+B Adapter", Category.ELECTRONICS, 2499, true));
        rows.add(fixture("FIX-006", "AB Adapter", Category.ELECTRONICS, 1999, true));
        rows.add(fixture("FIX-007", "Alpha Notebook", Category.OFFICE, 1500, true));

        for (int i = 1; i <= generatedCount; i++) {
            String id = String.format(Locale.ROOT, "ITEM-%05d", i);
            Category category = CATEGORIES[i % CATEGORIES.length];
            String name = String.format(Locale.ROOT, "Catalog Item %05d", i);
            int priceCents = 500 + ((i * 37) % 25000);
            rows.add(fixture(id, name, category, priceCents, true));
        }

        String sql = "INSERT INTO products (id, name, name_key, category, price_cents, active) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.batchUpdate(sql, rows, 500, (ps, p) -> {
            ps.setString(1, p.getId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getNameKey());
            ps.setString(4, p.getCategory().name());
            ps.setInt(5, p.getPriceCents());
            ps.setBoolean(6, p.isActive());
        });
    }

    private static Product fixture(String id, String name, Category category, int priceCents, boolean active) {
        return new Product(id, name, name.toLowerCase(Locale.ROOT), category, priceCents, active);
    }
}

