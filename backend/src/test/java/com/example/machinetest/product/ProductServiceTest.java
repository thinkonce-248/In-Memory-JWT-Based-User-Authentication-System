package com.example.machinetest.product;

import com.example.machinetest.dto.ProductRequest;
import com.example.machinetest.entity.Product;
import com.example.machinetest.exception.InvalidPageRequestException;
import com.example.machinetest.exception.ProductNotFoundException;
import com.example.machinetest.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    void createsProduct() {
        Product product = new Product();
        product.setName("Laptop");
        product.setPrice(BigDecimal.valueOf(75000));
        product.setQuantity(10);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        var response = productService.create(validRequest());

        assertEquals("Laptop", response.name());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void returnsProductsWithPagination() {
        Product product = new Product();
        product.setName("Laptop");
        when(productRepository.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(product), PageRequest.of(0, 10), 25));

        var response = productService.findAll(0, 10, "price", "asc", null);

        assertEquals(1, response.content().size());
        assertEquals(25, response.totalElements());
    }

    @Test
    void filtersProductsByName() {
        when(productRepository.findByNameContainingIgnoreCase(any(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        var response = productService.findAll(0, 10, "name", "desc", "laptop");

        assertEquals(0, response.content().size());
        verify(productRepository).findByNameContainingIgnoreCase("laptop", any());
    }

    @Test
    void rejectsUnsupportedSortField() {
        assertThrows(InvalidPageRequestException.class,
                () -> productService.findAll(0, 10, "password", "asc", null));
    }

    @Test
    void rejectsMissingProduct() {
        UUID id = UUID.randomUUID();
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.findById(id));
    }

    @Test
    void deletesProduct() {
        UUID id = UUID.randomUUID();
        when(productRepository.existsById(id)).thenReturn(true);

        productService.delete(id);

        verify(productRepository).deleteById(id);
    }

    private ProductRequest validRequest() {
        return new ProductRequest("Laptop", "Developer Laptop", BigDecimal.valueOf(75000), 10);
    }
}