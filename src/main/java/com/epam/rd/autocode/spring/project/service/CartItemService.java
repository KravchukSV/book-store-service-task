package com.epam.rd.autocode.spring.project.service;


import com.epam.rd.autocode.spring.project.dto.CartItemDTO;

import java.util.List;

public interface CartItemService {
    void addToCart(String name, String bookName);
    List<CartItemDTO> getCartItems(String email);
    void removeFromCart(String email, String bookName);
    void updateQuantity(String email, String bookName, Integer quantity);

}
