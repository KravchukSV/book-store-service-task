package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.InsufficientBalanceException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.repo.*;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final BookRepository bookRepository;
    private final CartItemRepository cartItemRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<OrderDTO> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(order -> modelMapper.map(order, OrderDTO.class));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByClient(String email, Pageable pageable) {
        return orderRepository.findByClientEmail(email, pageable).stream()
                .map(order -> modelMapper.map(order, OrderDTO.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByEmployee(String email, Pageable pageable) {
        return orderRepository.findByEmployeeEmail(email, pageable).stream()
                .map(order -> modelMapper.map(order, OrderDTO.class))
                .toList();
    }

    @Override
    @Transactional
    public void processCheckout(String clientEmail) {
        log.info("Initiating checkout for client: {}", clientEmail);

        List<CartItem> cartItems = cartItemRepository.findAllByClientEmail(clientEmail);
        if (cartItems.isEmpty()) {
            log.warn("Checkout failed: Cart is empty for {}", clientEmail);
            throw new IllegalStateException("Кошик порожній");
        }

        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setClientEmail(clientEmail);
        orderDTO.setBookItems(cartItems.stream()
                .map(this::convertToBookItemDTO)
                .toList());

        addOrder(orderDTO);

        cartItemRepository.deleteAllInBatch(cartItems);
        log.info("Checkout successful. Cart cleared for client: {}", clientEmail);
    }

    @Override
    @Transactional
    public OrderDTO addOrder(OrderDTO orderDTO) {
        log.info("Creating order record for client: {}", orderDTO.getClientEmail());

        Client client = clientRepository.findByEmail(orderDTO.getClientEmail())
                .orElseThrow(NotFoundException::new);

        Order orderEntity = new Order();
        orderEntity.setClient(client);
        orderEntity.setOrderDate(LocalDateTime.now());

        BigDecimal totalAmount = processBookItemsMapping(orderEntity, orderDTO.getBookItems());

        deductBalance(client, totalAmount);
        orderEntity.setPrice(totalAmount);

        Order savedOrder = orderRepository.save(orderEntity);
        log.info("Order #{} saved. Total price: {}", savedOrder.getId(), totalAmount);

        return modelMapper.map(savedOrder, OrderDTO.class);
    }

    @Override
    @Transactional
    public void assignOrderToEmployee(Long id, String employeeEmail) {
        Order order = orderRepository.findById(id)
                .orElseThrow(NotFoundException::new);

        if (order.getEmployee() != null) {
            log.warn("Order {} already taken by {}", id, order.getEmployee().getEmail());
            throw new IllegalStateException();
        }

        Employee employee = employeeRepository.findByEmail(employeeEmail)
                .orElseThrow(NotFoundException::new);

        order.setEmployee(employee);
        log.info("Order {} successfully assigned to {}", id, employeeEmail);
    }


    private void deductBalance(Client client, BigDecimal amount) {
        if (client.getBalance().compareTo(amount) < 0) {
            log.error("Payment failed for {}: balance={}, required={}",
                    client.getEmail(), client.getBalance(), amount);
            throw new InsufficientBalanceException();
        }
        client.setBalance(client.getBalance().subtract(amount));
    }

    private BigDecimal processBookItemsMapping(Order orderEntity, List<BookItemDTO> itemsDTO) {
        BigDecimal total = BigDecimal.ZERO;

        for (BookItemDTO dto : itemsDTO) {
            Book book = bookRepository.findByName(dto.getBookName())
                    .orElseThrow(NotFoundException::new);

            BookItem bookItem = new BookItem();
            bookItem.setBook(book);
            bookItem.setQuantity(dto.getQuantity());
            bookItem.setOrder(orderEntity);

            orderEntity.getBookItems().add(bookItem);

            BigDecimal itemTotal = book.getPrice().multiply(BigDecimal.valueOf(dto.getQuantity()));
            total = total.add(itemTotal);
        }
        return total;
    }

    private BookItemDTO convertToBookItemDTO(CartItem cartItem) {
        BookItemDTO dto = new BookItemDTO();
        dto.setBookName(cartItem.getBook().getName());
        dto.setQuantity(cartItem.getQuantity());
        return dto;
    }
}