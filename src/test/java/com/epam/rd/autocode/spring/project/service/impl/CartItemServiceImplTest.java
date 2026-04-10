package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.CartItemDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.CartItem;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.CartItemRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartItemServiceImplTest {

    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private CartItemServiceImpl cartItemService;

    private final String email = "user@test.com";
    private final String bookName = "Java Guide";
    private Client client;
    private Book book;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setEmail(email);

        book = new Book();
        book.setName(bookName);
        book.setAuthor("Author");
        book.setPrice(BigDecimal.valueOf(100));

        cartItem = new CartItem();
        cartItem.setClient(client);
        cartItem.setBook(book);
        cartItem.setQuantity(1);
    }

    //test getCartItems
    @Test
    void getCartItemsSuccess() {
        when(cartItemRepository.findAllByClientEmail(email)).thenReturn(List.of(cartItem));

        List<CartItemDTO> result = cartItemService.getCartItems(email);
        assertThat(result).isNotEmpty().hasSize(1);
        assertThat(result.get(0).getSubtotal()).isEqualByComparingTo("100.00");
    }

    //test addToCart
    @Test
    void addToCartSuccess() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(bookRepository.findByName(bookName)).thenReturn(Optional.of(book));
        when(cartItemRepository.findByClientAndBook(client, book)).thenReturn(Optional.empty());

        cartItemService.addToCart(email, bookName);

        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    void addToCartIncrementExisting() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(bookRepository.findByName(bookName)).thenReturn(Optional.of(book));
        when(cartItemRepository.findByClientAndBook(client, book)).thenReturn(Optional.of(cartItem));

        cartItemService.addToCart(email, bookName);

        assertThat(cartItem.getQuantity()).isEqualTo(2);
        verify(cartItemRepository).save(cartItem);
    }

    //test removeFromCart
    @Test
    void removeFromCartSuccess() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(bookRepository.findByName(bookName)).thenReturn(Optional.of(book));
        when(cartItemRepository.findByClientAndBook(client, book)).thenReturn(Optional.of(cartItem));

        cartItemService.removeFromCart(email, bookName);

        verify(cartItemRepository).delete(cartItem);
    }

    @Test
    void removeFromCartNotFound() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(bookRepository.findByName(bookName)).thenReturn(Optional.of(book));
        when(cartItemRepository.findByClientAndBook(client, book)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartItemService.removeFromCart(email, bookName))
                .isInstanceOf(NotFoundException.class);

        verify(cartItemRepository, never()).delete(any());
    }

    //test updateQuantity
    @Test
    void updateQuantitySuccess() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(bookRepository.findByName(bookName)).thenReturn(Optional.of(book));
        when(cartItemRepository.findByClientAndBook(client, book)).thenReturn(Optional.of(cartItem));

        cartItemService.updateQuantity(email, bookName, 5);

        assertThat(cartItem.getQuantity()).isEqualTo(5);
    }

    @Test
    void updateQuantityRemoveFromCartSuccess() {
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));
        when(bookRepository.findByName(bookName)).thenReturn(Optional.of(book));
        when(cartItemRepository.findByClientAndBook(client, book)).thenReturn(Optional.of(cartItem));

        cartItemService.updateQuantity(email, bookName, 0);

        verify(cartItemRepository).delete(cartItem);
    }
}