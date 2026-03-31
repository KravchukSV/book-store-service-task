package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.InsufficientBalanceException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    public OrderServiceImpl(OrderRepository orderRepository, ClientRepository clientRepository, EmployeeRepository employeeRepository, BookRepository bookRepository, ModelMapper modelMapper) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.bookRepository = bookRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public List<OrderDTO> getOrdersByClient(String clientEmail) {
        return orderRepository
                .findAllByClient(clientRepository.findByEmail(clientEmail).orElseThrow(NotFoundException::new))
                .stream().map(order -> modelMapper.map(order, OrderDTO.class))
                .toList();
    }

    @Override
    public List<OrderDTO> getOrdersByEmployee(String employeeEmail) {

        return orderRepository
                .findAllByEmployee(employeeRepository.findByEmail(employeeEmail).orElseThrow(NotFoundException::new))
                .stream().map(order -> modelMapper.map(order, OrderDTO.class))
                .toList();
    }

    @Override
    @Transactional
    public OrderDTO addOrder(OrderDTO order) {
        Client client = clientRepository.findByEmail(order.getClientEmail()).orElseThrow(NotFoundException::new);
        Employee employee = employeeRepository.findByEmail(order.getEmployeeEmail()).orElseThrow(NotFoundException::new);

        Order orderEntity = new Order();
        orderEntity.setClient(client);
        orderEntity.setEmployee(employee);

        BigDecimal totalPrice = mapBookItemsToOrder(orderEntity, order.getBookItems());

        if (client.getBalance().compareTo(totalPrice) < 0) {
            throw new InsufficientBalanceException();
        }

        client.setBalance(client.getBalance().subtract(totalPrice));
        orderEntity.setPrice(totalPrice);


        return modelMapper.map(orderRepository.save(orderEntity), OrderDTO.class);
    }

    private BigDecimal mapBookItemsToOrder(Order orderEntity, List<BookItemDTO> bookItemsDTO) {
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (BookItemDTO bookItemDTO : bookItemsDTO) {
            Book book = bookRepository.findByName(bookItemDTO.getBookName())
                    .orElseThrow(NotFoundException::new);

            BookItem bookItemEntity = new BookItem();
            bookItemEntity.setBook(book);
            bookItemEntity.setOrder(orderEntity);
            bookItemEntity.setQuantity(bookItemDTO.getQuantity());

            orderEntity.getBookItems().add(bookItemEntity);

            totalPrice = totalPrice.add(book.getPrice().multiply(BigDecimal.valueOf(bookItemDTO.getQuantity())));
        }

        return totalPrice;
    }

}
