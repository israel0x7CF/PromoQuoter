package com.PromoQuoter.promo_quoter.services;

import com.PromoQuoter.promo_quoter.DTO.*;
import com.PromoQuoter.promo_quoter.Enums.OrderStatus;
import com.PromoQuoter.promo_quoter.Repositories.OrderRepository;
import com.PromoQuoter.promo_quoter.Repositories.ProductRepository;
import com.PromoQuoter.promo_quoter.models.Order;
import com.PromoQuoter.promo_quoter.models.OrderLine;
import com.PromoQuoter.promo_quoter.models.Product;
import com.PromoQuoter.promo_quoter.services.Promotion.PromotionContext;
import com.PromoQuoter.promo_quoter.services.Promotion.PromotionEngine;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CartService {
    private final ProductService productService;
    private final PromotionEngine promotionEngine;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public CartService(ProductService productService, PromotionEngine promotionEngine, ProductRepository productRepository, OrderRepository orderRepository) {
        this.productService = productService;
        this.promotionEngine = promotionEngine;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public CartQuoteResponseDTO calculateQuote(CartQuoteDTO cartQuote){
        List<Long> productIds = cartQuote.getItems().stream()
                .map(CartLineDTO::getProductId)
                .toList();

        Map<Long, Product> productMap = productService.getProductsMap(productIds);
        Map<Long, BigDecimal> itemPrices = new HashMap<>();
        Map<Long, BigDecimal> itemDiscounts = new HashMap<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderLineDto> lineItems = new ArrayList<>();


        for(CartLineDTO cartItem : cartQuote.getItems()){
            Product product  = productMap.get(cartItem.getProductId());
            if (product == null) {
                throw new RuntimeException("Product Not Found");
            }
            BigDecimal unitPrice = product.getPrice();
            BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            itemPrices.put(product.getId(), unitPrice);
            itemDiscounts.put(product.getId(), BigDecimal.ZERO);
            subtotal = subtotal.add(totalPrice);

            OrderLineDto lineItem = new OrderLineDto();
            lineItem.setProductId(product.getId());
            lineItem.setProductName(product.getProductName());
            lineItem.setQuantity(cartItem.getQuantity());
            lineItem.setUnitPrice(unitPrice);
            lineItem.setTotalPrice(totalPrice);
            lineItem.setDiscountAmount(BigDecimal.ZERO);
            lineItem.setFinalPrice(totalPrice);
            lineItems.add(lineItem);
        }

        // Apply promotions AFTER all line items are calculated
        PromotionContext promotionContext = PromotionContext.builder()
                .cartItems(cartQuote.getItems())
                .productMap(productMap)
                .itemPrices(itemPrices)
                .itemDiscounts(itemDiscounts)
                .customerSegment(cartQuote.getCustomerSegment())
                .build();
        var promotionResult = promotionEngine.applyPromotions(promotionContext);

        // Update line items with discounts AFTER promotions are applied
        for (OrderLineDto lineItem : lineItems) {
            BigDecimal discount = itemDiscounts.get(lineItem.getProductId());
            lineItem.setDiscountAmount(discount);
            lineItem.setFinalPrice(lineItem.getTotalPrice().subtract(discount));
        }

        BigDecimal finalTotal = subtotal.subtract(promotionResult.getTotalDiscount());

        CartQuoteResponseDTO response = new CartQuoteResponseDTO();
        response.setLineItems(lineItems);
        response.setAppliedPromotions(promotionResult.getAppliedPromotions());
        response.setSubtotal(subtotal);
        response.setTotalDiscount(promotionResult.getTotalDiscount());
        response.setFinalTotal(finalTotal);
        response.setQuoteId(UUID.randomUUID().toString());

        return response;
    }
    private void validateStockAndReserve(List<CartLineDTO> cartItems) {
        for (CartLineDTO cartItem : cartItems) {
            // Use optimistic locking to check stock
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Product not found: " + cartItem.getProductId()));

            if (product.getStock() < cartItem.getQuantity()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Insufficient stock for product: " + product.getProductName() +
                                ". Available: " + product.getStock() + ", Requested: " + cartItem.getQuantity());
            }

            // Reserve stock (decrement)
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);
        }
    }
    private Order createOrderFromQuote(CartQuoteDTO cartQuote, CartQuoteResponseDTO quote, String idempotencyKey) {
        Map<Long, Product> productMap = productService.getProductsMap(
                cartQuote.getItems().stream()
                        .map(CartLineDTO::getProductId)
                        .collect(Collectors.toList())
        );

        List<OrderLine> orderLines = new ArrayList<>();
        for (OrderLineDto lineItem : quote.getLineItems()) {
            Product product = productMap.get(lineItem.getProductId());

            OrderLine orderLine = OrderLine.builder()
                    .productId(product.getId())
                    .productName(product.getProductName())
                    .quantity(lineItem.getQuantity())
                    .unitPrice(lineItem.getUnitPrice())
                    .totalPrice(lineItem.getTotalPrice())
                    .discountAmount(lineItem.getDiscountAmount())
                    .build();

            orderLines.add(orderLine);
        }

        return Order.builder()
                .orderNumber(generateOrderNumber())
                .customerSegment(cartQuote.getCustomerSegment())
                .totalAmount(quote.getSubtotal())
                .finalAmount(quote.getFinalTotal())
                .orderDate(LocalDateTime.now())
                .items(orderLines)
                .idempotencyKey(idempotencyKey)
                .build();
    }

    private CartConfirmDTO createConfirmResponseFromOrder(Order order, String message,OrderStatus status) {
        CartConfirmDTO response = new CartConfirmDTO();
        response.setOrderId(order.getId().toString());
        response.setOrderNumber(order.getOrderNumber());
        response.setFinalPrice(order.getFinalAmount());
        response.setStatus(status);
        response.setMessage(message);
        return response;
    }

    private String generateOrderNumber() {
        return "ORDNUM-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
    @Transactional
    public CartConfirmDTO confirmOrder(CartQuoteDTO cartQuote, String idempotencyKey){
        if (idempotencyKey != null && !idempotencyKey.trim().isEmpty()) {
            Optional<Order> existingOrder = orderRepository.findByIdempotencyKey(idempotencyKey);

            if (existingOrder.isPresent()) {
                return createConfirmResponseFromOrder(existingOrder.get(),
                        "Order already processed with this idempotency key",OrderStatus.CONFLICT);
            }
        }
        CartQuoteResponseDTO quote = calculateQuote(cartQuote);
        validateStockAndReserve(cartQuote.getItems());

        Order order = createOrderFromQuote(cartQuote, quote, idempotencyKey);
        Order savedOrder = orderRepository.save(order);
        return createConfirmResponseFromOrder(savedOrder, "Order confirmed successfully",OrderStatus.SUCCESS);
    }
}

