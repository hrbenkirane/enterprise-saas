package com.enterprise.inventory.unit;

import com.enterprise.inventory.application.dto.CategoryDTO;
import com.enterprise.inventory.application.usecase.CategoryUseCaseImpl;
import com.enterprise.inventory.domain.model.Category;
import com.enterprise.inventory.domain.port.out.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryUseCaseImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryUseCaseImpl categoryUseCase;

    private Category sampleCategory;

    @BeforeEach
    void setUp() {
        sampleCategory = new Category("Electronics", "Electronic devices");
        sampleCategory.setId(1L);
    }

    @Test
    void findAll_shouldReturnAllCategories() {
        when(categoryRepository.findAll()).thenReturn(List.of(sampleCategory));

        List<CategoryDTO> result = categoryUseCase.findAll();

        assertEquals(1, result.size());
        assertEquals("Electronics", result.get(0).name());
    }

    @Test
    void findById_shouldReturnCategory_whenExists() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(sampleCategory));

        Optional<CategoryDTO> result = categoryUseCase.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("Electronics", result.get().name());
    }

    @Test
    void create_shouldSaveCategory() {
        when(categoryRepository.findByName("Electronics")).thenReturn(Optional.empty());
        when(categoryRepository.save(any())).thenReturn(sampleCategory);

        CategoryDTO dto = new CategoryDTO(null, "Electronics", "Electronic devices", 0);
        CategoryDTO result = categoryUseCase.create(dto);

        assertNotNull(result);
        assertEquals("Electronics", result.name());
    }

    @Test
    void create_shouldThrow_whenNameAlreadyExists() {
        when(categoryRepository.findByName("Electronics")).thenReturn(Optional.of(sampleCategory));

        CategoryDTO dto = new CategoryDTO(null, "Electronics", "desc", 0);
        assertThrows(IllegalArgumentException.class, () -> categoryUseCase.create(dto));
    }

    @Test
    void update_shouldUpdateCategory() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(sampleCategory));
        when(categoryRepository.update(any())).thenReturn(sampleCategory);

        CategoryDTO dto = new CategoryDTO(1L, "Updated", "Updated desc", 0);
        CategoryDTO result = categoryUseCase.update(1L, dto);

        assertNotNull(result);
        verify(categoryRepository).update(any());
    }

    @Test
    void delete_shouldRemoveCategory_whenNoProducts() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(sampleCategory));
        when(categoryRepository.countProductsInCategory(1L)).thenReturn(0L);

        categoryUseCase.delete(1L);

        verify(categoryRepository).deleteById(1L);
    }

    @Test
    void delete_shouldThrow_whenCategoryHasProducts() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(sampleCategory));
        when(categoryRepository.countProductsInCategory(1L)).thenReturn(5L);

        assertThrows(IllegalStateException.class, () -> categoryUseCase.delete(1L));
    }
}
