package com.belongi.api.seed.category;

import com.belongi.api.modules.category.entity.Category;
import com.belongi.api.modules.category.repository.CategoryRepository;
import com.belongi.api.seed.core.DataSeeder;
import com.belongi.api.seed.core.SeedOrder;
import com.belongi.api.seed.core.SeedProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CategoryDataSeeder implements DataSeeder {

    private record CategorySeedItem(String name, String description) {}

    private static final List<CategorySeedItem> DEFAULT_CATEGORIES = List.of(
            new CategorySeedItem("Wallets & Purses", "Leather wallets, cardholders, coin pouches, and purses"),
            new CategorySeedItem("Mobile Phones", "Smartphones, feature phones, and phone cases"),
            new CategorySeedItem("Keys", "House keys, vehicle keys, key fobs, and keychains"),
            new CategorySeedItem("Bags & Backpacks", "Backpacks, handbags, laptop bags, luggage, and tote bags"),
            new CategorySeedItem("IDs & Cards", "National IDs, driving licenses, student IDs, passports, and bank cards"),
            new CategorySeedItem("Electronics", "Laptops, tablets, earbuds, headphones, smartwatches, and chargers"),
            new CategorySeedItem("Eyewear", "Prescription glasses, sunglasses, and spectacle cases"),
            new CategorySeedItem("Documents", "Certificates, notebooks, folders, and official paperwork"),
            new CategorySeedItem("Jewelry & Watches", "Rings, necklaces, bracelets, earrings, and wristwatches"),
            new CategorySeedItem("Other", "Miscellaneous personal belongings not listed above")
    );

    private final SeedProperties seedProperties;
    private final CategoryRepository categoryRepository;

    @Override
    public String getName() {
        return "category-seeder";
    }

    @Override
    public int getOrder() {
        return SeedOrder.CATEGORY;
    }

    @Override
    public boolean isEnabled() {
        return seedProperties.getCategory().isEnabled();
    }

    @Override
    public void seed() {
        int insertedCount = 0;

        for (CategorySeedItem item : DEFAULT_CATEGORIES) {
            if (categoryRepository.existsByNameIgnoreCase(item.name())) {
                continue;
            }

            Category category = new Category();
            category.setName(item.name());
            category.setDescription(item.description());
            category.setParent(null);
            category.setIsActive(true);

            try {
                categoryRepository.saveAndFlush(category);
                insertedCount++;
            } catch (DataIntegrityViolationException ex) {
                log.warn("Category '{}' already inserted concurrently; skipping.", item.name());
            }
        }

        if (insertedCount > 0) {
            log.info("Seeded {} default categories.", insertedCount);
        } else {
            log.info("All default categories already exist. Skipping category seed.");
        }
    }
}
