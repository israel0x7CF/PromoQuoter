package com.PromoQuoter.promo_quoter.controllers;

import com.PromoQuoter.promo_quoter.DTO.ApiResponse;
import com.PromoQuoter.promo_quoter.DTO.ProductDto;
import com.PromoQuoter.promo_quoter.models.Product;
import com.PromoQuoter.promo_quoter.services.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
    ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/")
    public ResponseEntity<ApiResponse<Product>> CreateProducts(@Valid @RequestBody ProductDto data){
        try {
            Product product  = this.productService.createProduct(data);

            ApiResponse<Product> response = ApiResponse.success("Product saved !",product);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            ApiResponse<Product> response = ApiResponse.error("Operation Failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }

    }

    @GetMapping("/")
    public ResponseEntity<ApiResponse<List<Product>>> getAllProducts(){
        try {
            List<Product> product  = this.productService.getAllProducts();
            if(product.isEmpty()){
                ApiResponse<List<Product>> response = ApiResponse.success("No Products Found!",product);
                return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
            }
            ApiResponse<List<Product>> response = ApiResponse.success("Products retrieved successfully",product);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
        } catch (Exception e) {
            ApiResponse<Product> response = ApiResponse.error("Operation Failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDto request)
    {
        try{
            Product product  = this.productService.updateProduct(id,request);
            ApiResponse<Product> response = ApiResponse.success("Product saved !",product);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            ApiResponse<Product> response = ApiResponse.error("Operation Failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }

    }


}
