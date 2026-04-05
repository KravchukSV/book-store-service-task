package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.InsufficientBalanceException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.repo.*;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final BookRepository bookRepository;
    private final CartItemRepository cartItemRepository;
    private final ModelMapper modelMapper;

    public OrderServiceImpl(OrderRepository orderRepository, ClientRepository clientRepository, EmployeeRepository employeeRepository, BookRepository bookRepository, CartItemRepository cartItemRepository, ModelMapper modelMapper) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.bookRepository = bookRepository;
        this.cartItemRepository = cartItemRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public List<OrderDTO> getOrdersByClient(String clientEmail, Pageable pageable) {
        log.debug("Fetching orders for client: email={}, pageable={}", clientEmail, pageable);

        return orderRepository
                .findAllByClient(clientRepository.findByEmail(clientEmail).orElseThrow(() -> {
                    log.warn("Search failed: Client with email {} not found", clientEmail);
                    return new NotFoundException();
                }), pageable)
                .stream().map(order -> modelMapper.map(order, OrderDTO.class))
                .toList();
    }

    @Override
    public List<OrderDTO> getOrdersByEmployee(String employeeEmail, Pageable pageable) {
        log.debug("Fetching orders for employee: email={}, pageable={}", employeeEmail, pageable);

        return orderRepository
                .findAllByEmployee(employeeRepository.findByEmail(employeeEmail).orElseThrow(() -> {
                    log.warn("Search failed: Employee with email {} not found", employeeEmail);
                    return new NotFoundException();
                }), pageable)
                .stream().map(order -> modelMapper.map(order, OrderDTO.class))
                .toList();
    }

    @Override
    @Transactional
    public OrderDTO addOrder(OrderDTO order) {
        log.info("Initiating new order creation for client: {}", order.getClientEmail());

        Client client = clientRepository.findByEmail(order.getClientEmail()).orElseThrow(() -> {
            log.error("Order creation failed: Client {} not found", order.getClientEmail());
            return new NotFoundException();
        });

        Order orderEntity = new Order();
        orderEntity.setClient(client);

        BigDecimal totalPrice = mapBookItemsToOrder(orderEntity, order.getBookItems());
        log.debug("Calculated total price for order: {}", totalPrice);

        if (client.getBalance().compareTo(totalPrice) < 0) {
            log.warn("Order rejected: Insufficient balance for client {}. Required: {}, Available: {}",
                    client.getEmail(), totalPrice, client.getBalance());
            throw new InsufficientBalanceException();
        }

        client.setBalance(client.getBalance().subtract(totalPrice));
        orderEntity.setPrice(totalPrice);

        Order savedOrder = orderRepository.save(orderEntity);
        log.info("Order successfully created with ID: {} for client: {}", savedOrder.getId(), client.getEmail());

        return modelMapper.map(savedOrder, OrderDTO.class);
    }

    @Override
    @Transactional
    public void processCheckout(String clientEmail) {
        log.info("Starting checkout process for client: {}", clientEmail);

        List<CartItem> cartItems = cartItemRepository.findAllByClientEmail(clientEmail);

        if (cartItems.isEmpty()) {
            log.warn("Checkout failed: Cart is empty for client {}", clientEmail);
            throw new IllegalStateException("Кошик порожній");
        }

        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setClientEmail(clientEmail);

        List<BookItemDTO> bookItemsDTO = cartItems.stream().map(cartItem -> {
            BookItemDTO itemDTO = new BookItemDTO();
            itemDTO.setBookName(cartItem.getBook().getName());
            itemDTO.setQuantity(cartItem.getQuantity());
            return itemDTO;
        }).toList();

        orderDTO.setBookItems(bookItemsDTO);

        addOrder(orderDTO);

        cartItemRepository.deleteByClient(clientRepository.findByEmail(clientEmail).orElseThrow());
        log.info("Checkout completed and cart cleared for client: {}", clientEmail);
    }

    private BigDecimal mapBookItemsToOrder(Order orderEntity, List<BookItemDTO> bookItemsDTO) {
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (BookItemDTO bookItemDTO : bookItemsDTO) {
            log.debug("Mapping book item: name={}, quantity={}", bookItemDTO.getBookName(), bookItemDTO.getQuantity());

            Book book = bookRepository.findByName(bookItemDTO.getBookName())
                    .orElseThrow(() -> {
                        log.error("Mapping failed: Book '{}' not found", bookItemDTO.getBookName());
                        return new NotFoundException();
                    });

            BookItem bookItemEntity = modelMapper.map(bookItemDTO, BookItem.class);
            bookItemEntity.setBook(book);
            bookItemEntity.setOrder(orderEntity);
            bookItemEntity.setQuantity(bookItemDTO.getQuantity());

            orderEntity.getBookItems().add(bookItemEntity);

            totalPrice = totalPrice.add(book.getPrice().multiply(BigDecimal.valueOf(bookItemDTO.getQuantity())));
        }

        return totalPrice;
    }
}