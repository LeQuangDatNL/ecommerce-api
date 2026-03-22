package com.dat.ecommerce.controller;

import com.dat.ecommerce.entity.Cart;
import com.dat.ecommerce.entity.CartItem;
import com.dat.ecommerce.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    @Autowired
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/user/{userId}")
    public Cart getCartByUserId(@PathVariable Long userId) {
        return cartService.getCartByUserId(userId);
    }

    @PostMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Cart createCart(@PathVariable Long userId) {
        return cartService.createCart(userId);
    }

    @PostMapping("/user/{userId}/add")
    public CartItem addItemToCart(@PathVariable Long userId,
                                  @RequestParam Long productId,
                                  @RequestParam Integer quantity) {
        return cartService.addItemToCart(userId, productId, quantity);
    }

    @DeleteMapping("/user/{userId}/remove/{productId}")
    public ResponseEntity<Void> removeItemFromCart(@PathVariable Long userId, @PathVariable Long productId) {
        cartService.removeItemFromCart(userId, productId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/user/{userId}/clear")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }
}