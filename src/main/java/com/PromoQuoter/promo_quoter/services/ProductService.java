package com.PromoQuoter.promo_quoter.services;

import com.PromoQuoter.promo_quoter.DTO.ProductDto;
import com.PromoQuoter.promo_quoter.Repositories.ProductRepository;
import com.PromoQuoter.promo_quoter.Utils.ProductMapper;
import com.PromoQuoter.promo_quoter.models.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private ProductRepository productRepo;
    @Autowired
    private ProductMapper productMapper;
    public ProductService(ProductRepository productRepo,ProductMapper productMapper) {
        this.productRepo = productRepo;
        this.productMapper = productMapper;
    }




    public List<Product> getAllProducts(){
        return this.productRepo.findAll();
    }

    public Product getProductById(long productId){
        return this.productRepo.findById(productId).orElseThrow(()-> new RuntimeException("Product Not Found"));
    }

    public Product createProduct(ProductDto productdto){
        Product product = productMapper.toEntity(productdto);
        return this.productRepo.save(product);
    }
    public Product updateProduct(long prodId,ProductDto productPayload){
        Product product = this.getProductById(prodId);
        product.setProductName(productPayload.getProductName());
        product.setProductCategory(productPayload.getProductCategory());
        product.setPrice(productPayload.getPrice());
        product.setStock(productPayload.getStock());
        product.setProductCategory(productPayload.getProductCategory());

      return  this.productRepo.save(product);

    }

    public Map<Long, Product> getProductsMap(List<Long> productIds) {
        List<Product> products = productRepo.findByIdIn(productIds);
        return products.stream()
                .collect(Collectors.toMap(Product::getId, product -> product));
    }





}
