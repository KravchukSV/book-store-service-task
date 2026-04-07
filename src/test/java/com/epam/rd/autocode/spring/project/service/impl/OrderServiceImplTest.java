package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.InsufficientBalanceException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class OrderServiceImplTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Client client;
    private Book book;

    @BeforeEach
    void setUp() {
        // --- Client ---
        client = new Client();
        client.setEmail("test@mail.com");
        client.setName("Test");
        client.setPassword(passwordEncoder.encode("123")); // 🔥 обов'язково
        client.setBalance(BigDecimal.valueOf(1000));

        clientRepository.save(client);

        // --- Book ---
        book = new Book();
        book.setName("Java");
        book.setPrice(BigDecimal.valueOf(100));

        bookRepository.save(book);
    }

    // ✅ Успішне створення замовлення
    @Test
    void addOrder_success() {
        // given
        BookItemDTO item = new BookItemDTO();
        item.setBookName("Java");
        item.setQuantity(2);

        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setClientEmail("test@mail.com");
        orderDTO.setBookItems(List.of(item));

        // when
        OrderDTO result = orderService.addOrder(orderDTO);

        // then
        assertNotNull(result);
        assertEquals(1, orderRepository.count());

        Order savedOrder = orderRepository.findAll().get(0);
        assertEquals(BigDecimal.valueOf(200), savedOrder.getPrice());

        Client updatedClient = clientRepository.findByEmail("test@mail.com").get();
        assertEquals(BigDecimal.valueOf(800), updatedClient.getBalance());
    }

    // ❌ Недостатньо грошей
    @Test
    void addOrder_insufficientBalance() {
        // given
        client.setBalance(BigDecimal.valueOf(50));
        clientRepository.save(client);

        BookItemDTO item = new BookItemDTO();
        item.setBookName("Java");
        item.setQuantity(1);

        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setClientEmail("test@mail.com");
        orderDTO.setBookItems(List.of(item));

        // then
        assertThrows(InsufficientBalanceException.class,
                () -> orderService.addOrder(orderDTO));
    }

    // ❌ Клієнт не знайдений
    @Test
    void addOrder_clientNotFound() {
        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setClientEmail("wrong@mail.com");
        orderDTO.setBookItems(List.of());

        assertThrows(NotFoundException.class,
                () -> orderService.addOrder(orderDTO));
    }

    // ❌ Книга не знайдена
    @Test
    void addOrder_bookNotFound() {
        BookItemDTO item = new BookItemDTO();
        item.setBookName("Unknown");
        item.setQuantity(1);

        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setClientEmail("test@mail.com");
        orderDTO.setBookItems(List.of(item));

        assertThrows(NotFoundException.class,
                () -> orderService.addOrder(orderDTO));
    }
}

