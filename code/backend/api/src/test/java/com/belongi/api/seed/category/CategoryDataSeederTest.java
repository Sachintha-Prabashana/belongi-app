package com.belongi.api.seed.category;

import com.belongi.api.modules.category.entity.Category;
import com.belongi.api.modules.category.repository.CategoryRepository;
import com.belongi.api.seed.core.SeedOrder;
import com.belongi.api.seed.core.SeedProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryDataSeederTest {

    @Mock
    private CategoryRepository categoryRepository;

    private SeedProperties seedProperties;
    private CategoryDataSeeder seeder;

    @BeforeEach
    void setUp() {
        seedProperties = new SeedProperties();
        seeder = new CategoryDataSeeder(seedProperties, categoryRepository);
    }

    @Test
    void metadata_reportsExpectedNameOrderAndDefaultEnabled() {
        assertThat(seeder.getName()).isEqualTo("category-seeder");
        assertThat(seeder.getOrder()).isEqualTo(SeedOrder.CATEGORY);
        assertThat(seeder.isEnabled()).isTrue();
    }

    @Test
    void seed_emptyDatabase_insertsAll10ActiveRootCategories() {
        when(categoryRepository.existsByNameIgnoreCase(anyString())).thenReturn(false);

        seeder.seed();

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository, times(10)).saveAndFlush(captor.capture());

        List<Category> saved = captor.getAllValues();
        assertThat(saved).hasSize(10);
        assertThat(saved).allSatisfy(c -> {
            assertThat(c.getParent()).isNull();
            assertThat(c.getIsActive()).isTrue();
            assertThat(c.getName()).isNotBlank();
            assertThat(c.getDescription()).isNotBlank();
        });
    }

    @Test
    void seed_whenAllCategoriesExist_skipsWithoutSaving() {
        when(categoryRepository.existsByNameIgnoreCase(anyString())).thenReturn(true);

        seeder.seed();

        verify(categoryRepository, never()).saveAndFlush(any());
    }

    @Test
    void seed_whenSomeCategoriesExist_insertsOnlyMissingOnes() {
        when(categoryRepository.existsByNameIgnoreCase(anyString())).thenReturn(true);
        when(categoryRepository.existsByNameIgnoreCase("Keys")).thenReturn(false);
        when(categoryRepository.existsByNameIgnoreCase("Other")).thenReturn(false);

        seeder.seed();

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository, times(2)).saveAndFlush(captor.capture());

        assertThat(captor.getAllValues())
                .extracting(Category::getName)
                .containsExactly("Keys", "Other");
    }

    @Test
    void seed_whenConcurrentInsertThrowsDataIntegrityViolation_continuesGracefully() {
        when(categoryRepository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(categoryRepository.saveAndFlush(any(Category.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertThatCode(() -> seeder.seed()).doesNotThrowAnyException();
        verify(categoryRepository, times(10)).saveAndFlush(any(Category.class));
    }
}
