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
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class CartItemServiceImpl implements CartItemService {

    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final ClientRepository clientRepository;

    public CartItemServiceImpl(CartItemRepository cartItemRepository,
                               BookRepository bookRepository,
                               ClientRepository clientRepository) {
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
        this.clientRepository = clientRepository;
    }

    @Transactional
    @Override
    public void addToCart(String email, String bookName) {
        Client client = clientRepository.findByEmail(email).orElseThrow();
        Book book = bookRepository.findByName(bookName).orElseThrow();

        Optional<CartItem> existingItem = cartItemRepository.findByClientAndBook(client, book);

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + 1);
        } else {
            CartItem newItem = new CartItem();
            newItem.setClient(client);
            newItem.setBook(book);
            newItem.setQuantity(1);
            cartItemRepository.save(newItem);
        }
    }

    @Transactional
    @Override
    public List<CartItemDTO> getCartItems(String email) {
        List<CartItem> entities = cartItemRepository.findAllByClientEmail(email);

        return entities.stream().map(entity -> {
            CartItemDTO dto = new CartItemDTO();
            dto.setBookName(entity.getBook().getName());
            dto.setAuthor(entity.getBook().getAuthor());
            dto.setPrice(entity.getBook().getPrice());
            dto.setQuantity(entity.getQuantity());
            dto.setSubtotal(entity.getBook().getPrice().multiply(BigDecimal.valueOf(entity.getQuantity())));
            return dto;
        }).toList();
    }

    @Transactional
    @Override
    public void removeFromCart(String email, String bookName) {
        Client client = clientRepository.findByEmail(email).orElseThrow();
        Book book = bookRepository.findByName(bookName).orElseThrow();
        CartItem cartItem = cartItemRepository.findByClientAndBook(client, book).orElseThrow();
        cartItemRepository.delete(cartItem);
    }

    @Transactional
    @Override
    public void updateQuantity(String email, String bookName, Integer quantity) {
        if (quantity < 1) {
            removeFromCart(email, bookName);
            return;
        }

        Client client = clientRepository.findByEmail(email)
                .orElseThrow(NotFoundException::new);
        Book book = bookRepository.findByName(bookName)
                .orElseThrow(NotFoundException::new);

        CartItem cartItem = cartItemRepository.findByClientAndBook(client, book)
                .orElseThrow(NotFoundException::new);

        cartItem.setQuantity(quantity);
    }
}
