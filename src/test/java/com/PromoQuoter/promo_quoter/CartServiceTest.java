package com.PromoQuoter.promo_quoter;

import com.PromoQuoter.promo_quoter.DTO.*;
import com.PromoQuoter.promo_quoter.Enums.OrderStatus;
import com.PromoQuoter.promo_quoter.Enums.ProductCategory;
import com.PromoQuoter.promo_quoter.Repositories.OrderRepository;
import com.PromoQuoter.promo_quoter.Repositories.ProductRepository;
import com.PromoQuoter.promo_quoter.models.Order;
import com.PromoQuoter.promo_quoter.models.Product;
import com.PromoQuoter.promo_quoter.services.CartService;
import com.PromoQuoter.promo_quoter.services.ProductService;
import com.PromoQuoter.promo_quoter.services.Promotion.PromotionContext;
import com.PromoQuoter.promo_quoter.services.Promotion.PromotionEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock private ProductService productService;
    @Mock private PromotionEngine promotionEngine;
    @Mock private ProductRepository productRepository;
    @Mock private OrderRepository orderRepository;

    @InjectMocks private CartService cartService;

    @Test
    void calculateQuote_ValidCart_ReturnsQuoteWithPromotions() {
        // Given
        Product product = Product.builder()
                .id(1L)
                .productName("Laptop")
                .productCategory(ProductCategory.ELECTRONICS)
                .price(new BigDecimal("100.00"))
                .stock(50)
                .build();

        CartQuoteDTO cartQuote = new CartQuoteDTO();
        cartQuote.setItems(List.of(new CartLineDTO(1L, 2)));
        cartQuote.setCustomerSegment("REGULAR");

        PromotionResultDto promotionResult = new PromotionResultDto(
                List.of(new AppliedPromotionDto()),
                new BigDecimal("10.00")
        );

        when(productService.getProductsMap(List.of(1L))).thenReturn(Map.of(1L, product));
        when(promotionEngine.applyPromotions(any(PromotionContext.class))).thenReturn(promotionResult);

        // When
        CartQuoteResponseDTO result = cartService.calculateQuote(cartQuote);

        // Then
        assertThat(result.getSubtotal()).isEqualByComparingTo("200.00");
        assertThat(result.getTotalDiscount()).isEqualByComparingTo("10.00");
        assertThat(result.getFinalTotal()).isEqualByComparingTo("190.00");
        assertThat(result.getQuoteId()).isNotNull();
        assertThat(result.getLineItems()).hasSize(1);
    }

    @Test
    void calculateQuote_ProductNotFound_ThrowsException() {
        // Given
        CartQuoteDTO cartQuote = new CartQuoteDTO();
        cartQuote.setItems(List.of(new CartLineDTO(1L, 2)));
        cartQuote.setCustomerSegment("REGULAR");

        when(productService.getProductsMap(List.of(1L))).thenReturn(Map.of());

        // When/Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cartService.calculateQuote(cartQuote));

        assertThat(exception.getMessage()).isEqualTo("Product Not Found");
    }

    @Test
    void confirmOrder_WithIdempotencyKey_ReturnsConflict() {
        // Given
        Order existingOrder = Order.builder()
                .id(1L)
                .orderNumber("ORDNUM-123")
                .finalAmount(new BigDecimal("100.00"))
                .idempotencyKey("test-key")
                .build();

        when(orderRepository.findByIdempotencyKey("test-key")).thenReturn(Optional.of(existingOrder));

        // When
        CartConfirmDTO result = cartService.confirmOrder(new CartQuoteDTO(), "test-key");

        // Then
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CONFLICT);
        assertThat(result.getOrderId()).isEqualTo("1");
        assertThat(result.getMessage()).contains("idempotency key");
    }

    @Test
    void confirmOrder_NewOrder_ReturnsSuccess() {
        // Given
        CartQuoteDTO cartQuote = new CartQuoteDTO();
        cartQuote.setItems(List.of(new CartLineDTO(1L, 2)));
        cartQuote.setCustomerSegment("REGULAR");

        Product product = Product.builder()
                .id(1L)
                .stock(10)
                .productName("Laptop")
                .price(new BigDecimal("100.00"))
                .build();

        CartQuoteResponseDTO quoteResponse = new CartQuoteResponseDTO();
        quoteResponse.setFinalTotal(new BigDecimal("180.00"));
        quoteResponse.setSubtotal(new BigDecimal("200.00"));

        when(orderRepository.findByIdempotencyKey(any())).thenReturn(Optional.empty());
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productService.getProductsMap(any())).thenReturn(Map.of(1L, product));
        when(promotionEngine.applyPromotions(any())).thenReturn(new PromotionResultDto(List.of(), BigDecimal.ZERO));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order order = inv.getArgument(0);
            order.setId(1L);
            return order;
        });

        // When
        CartConfirmDTO result = cartService.confirmOrder(cartQuote, "new-key");

        // Then
        assertThat(result.getStatus()).isEqualTo(OrderStatus.SUCCESS);
        assertThat(result.getMessage()).isEqualTo("Order confirmed successfully");
        verify(productRepository).save(product); // Verify stock was updated
    }

    @Test
    void confirmOrder_InsufficientStock_ThrowsConflict() {
        // Given
        CartQuoteDTO cartQuote = new CartQuoteDTO();
        cartQuote.setItems(List.of(new CartLineDTO(1L, 10)));

        Product product = Product.builder()
                .id(1L)
                .stock(5) // Only 5 available
                .productName("Laptop")
                .price(new BigDecimal("100.00"))
                .build();

        when(orderRepository.findByIdempotencyKey(any())).thenReturn(Optional.empty());
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When/Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> cartService.confirmOrder(cartQuote, "test-key"));

        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(exception.getReason()).contains("Insufficient stock");
    }

    @Test
    void confirmOrder_ProductNotFound_ThrowsNotFound() {
        // Given
        CartQuoteDTO cartQuote = new CartQuoteDTO();
        cartQuote.setItems(List.of(new CartLineDTO(1L, 2)));

        when(orderRepository.findByIdempotencyKey(any())).thenReturn(Optional.empty());
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // When/Then
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> cartService.confirmOrder(cartQuote, "test-key"));

        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}