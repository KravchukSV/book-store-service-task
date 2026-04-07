package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.CartItemDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.CartItem;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.CartItemRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.CartItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartItemServiceImpl implements CartItemService {

    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final ClientRepository clientRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CartItemDTO> getCartItems(String email) {
        log.debug("Fetching cart items for client: {}", email);
        // Використовуємо наш оптимізований метод репозиторію
        return cartItemRepository.findAllByClientEmail(email).stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional
    public void addToCart(String email, String bookName) {
        log.info("Adding book '{}' to cart for: {}", bookName, email);

        Client client = clientRepository.findByEmail(email)
                .orElseThrow(NotFoundException::new);
        Book book = bookRepository.findByName(bookName)
                .orElseThrow(NotFoundException::new);

        CartItem cartItem = cartItemRepository.findByClientAndBook(client, book)
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setClient(client);
                    newItem.setBook(book);
                    newItem.setQuantity(0);
                    return newItem;
                });

        cartItem.setQuantity(cartItem.getQuantity() + 1);
        cartItemRepository.save(cartItem);
    }

    @Override
    @Transactional
    public void removeFromCart(String email, String bookName) {
        CartItem cartItem = findCartItem(email, bookName);
        cartItemRepository.delete(cartItem);
        log.info("Removed '{}' from cart for {}", bookName, email);
    }

    @Override
    @Transactional
    public void updateQuantity(String email, String bookName, Integer quantity) {
        if (quantity < 1) {
            removeFromCart(email, bookName);
            return;
        }

        CartItem cartItem = findCartItem(email, bookName);
        cartItem.setQuantity(quantity);
    }


    private CartItem findCartItem(String email, String bookName) {
        Client client = clientRepository.findByEmail(email)
                .orElseThrow(NotFoundException::new);
        Book book = bookRepository.findByName(bookName)
                .orElseThrow(NotFoundException::new);

        return cartItemRepository.findByClientAndBook(client, book)
                .orElseThrow(NotFoundException::new);
    }

    private CartItemDTO convertToDTO(CartItem entity) {
        CartItemDTO dto = new CartItemDTO();
        dto.setBookName(entity.getBook().getName());
        dto.setAuthor(entity.getBook().getAuthor());
        dto.setPrice(entity.getBook().getPrice());
        dto.setQuantity(entity.getQuantity());
        dto.setSubtotal(entity.getBook().getPrice().multiply(BigDecimal.valueOf(entity.getQuantity())));
        return dto;
    }
}
