package com.PromoQuoter.promo_quoter.controllers;

import com.PromoQuoter.promo_quoter.DTO.ApiResponse;
import com.PromoQuoter.promo_quoter.DTO.CartConfirmDTO;
import com.PromoQuoter.promo_quoter.DTO.CartQuoteDTO;
import com.PromoQuoter.promo_quoter.DTO.CartQuoteResponseDTO;
import com.PromoQuoter.promo_quoter.Enums.OrderStatus;
import com.PromoQuoter.promo_quoter.services.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartController
{

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/quote")
    public ResponseEntity<ApiResponse<CartQuoteResponseDTO>> calculateQuote(@Valid @RequestBody CartQuoteDTO request) {
        try {
            CartQuoteResponseDTO response = cartService.calculateQuote(request);
            ApiResponse<CartQuoteResponseDTO> res = ApiResponse.success("Added To Cart Successfully",response);
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            ApiResponse<CartQuoteResponseDTO> response = ApiResponse.error("Operation Failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }

    }

    @PostMapping("/confirm")
    public ResponseEntity<ApiResponse<CartConfirmDTO>> confirmOrder(
            @Valid @RequestBody CartQuoteDTO request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {

        try{
        CartConfirmDTO response = cartService.confirmOrder(request, idempotencyKey);
        if(response.getStatus() == OrderStatus.CONFLICT){
            ApiResponse<CartConfirmDTO> res = ApiResponse.success("Failed To Confirm Cart",response);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(res);
        }
        ApiResponse<CartConfirmDTO> res = ApiResponse.success("Added To Cart Successfully",response);
        return ResponseEntity.ok(res);

    } catch (Exception e) {
    ApiResponse< CartConfirmDTO> response = ApiResponse.error("Operation Failed");
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
}
    }
}
