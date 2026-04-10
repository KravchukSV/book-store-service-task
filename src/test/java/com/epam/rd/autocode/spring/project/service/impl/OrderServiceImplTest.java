package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.InsufficientBalanceException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.repo.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.OngoingStubbing;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private ModelMapper modelMapper;



    @InjectMocks
    private OrderServiceImpl orderService;

    private Client client;
    private Employee employee;
    private Book book;
    private Order order;
    private OrderDTO orderDTO;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setEmail("client@test.com");
        client.setBalance(BigDecimal.valueOf(1000));

        employee = new Employee();
        employee.setEmail("employee@test.com");

        book = new Book();
        book.setName("Clean Code");
        book.setPrice(BigDecimal.valueOf(200));

        order = new Order();
        order.setId(1L);
        order.setClient(client);
        order.setPrice(BigDecimal.valueOf(200));
        order.setStatus(OrderStatus.NEW);
        order.setBookItems(new ArrayList<>());

        orderDTO = new OrderDTO();
        orderDTO.setClientEmail("client@test.com");
        BookItemDTO itemDTO = new BookItemDTO();
        itemDTO.setBookName("Clean Code");
        itemDTO.setQuantity(1);
        orderDTO.setBookItems(List.of(itemDTO));
    }


    //test getAllOrders
    @Test
    void getAllOrdersSuccess() {
        Page<Order> page = new PageImpl<>(List.of(order));
        Pageable pageable = PageRequest.of(0, 10);

        when(orderRepository.findAll(pageable)).thenReturn(page);
        when(modelMapper.map(any(), eq(OrderDTO.class))).thenReturn(orderDTO);

        Page<OrderDTO> result = orderService.getAllOrders(pageable, null);

        assertThat(result).isNotEmpty();
        verify(orderRepository).findAll(any(Pageable.class));
    }

    @Test
    void getAllOrdersWithStatusSuccess() {
        Page<Order> page = new PageImpl<>(List.of(order));
        Pageable pageable = PageRequest.of(0, 10);
        OrderStatus status = OrderStatus.NEW;

        when(orderRepository.findByStatus(status, pageable)).thenReturn(page);
        when(modelMapper.map(any(), eq(OrderDTO.class))).thenReturn(orderDTO);

        Page<OrderDTO> result = orderService.getAllOrders(pageable, status);

        assertThat(result).isNotEmpty();

        verify(orderRepository).findByStatus(eq(status), eq(pageable));
        verify(orderRepository, never()).findAll(any(Pageable.class));
    }

    //test getOrdersByClient
    @Test
    void getOrdersByClientSuccess() {
        Page<Order> page = new PageImpl<>(List.of(order));
        Pageable pageable = PageRequest.of(0, 10);

        when(orderRepository.findByClientEmail(client.getEmail(), pageable)).thenReturn(page);
        when(modelMapper.map(any(), eq(OrderDTO.class))).thenReturn(orderDTO);

        Page<OrderDTO> result = orderService.getOrdersByClient(client.getEmail(), pageable, null);

        assertThat(result).isNotEmpty();
        verify(orderRepository).findByClientEmail(any(String.class), any(Pageable.class));
    }

    @Test
    void getOrdersByClientStatusSuccess() {
        Page<Order> page = new PageImpl<>(List.of(order));
        Pageable pageable = PageRequest.of(0, 10);
        OrderStatus status = OrderStatus.NEW;

        when(orderRepository.findByStatusAndClientEmail(status, pageable, client.getEmail())).thenReturn(page);
        when(modelMapper.map(any(), eq(OrderDTO.class))).thenReturn(orderDTO);

        Page<OrderDTO> result = orderService.getOrdersByClient(client.getEmail(), pageable, status);

        assertThat(result).isNotEmpty();

        verify(orderRepository).findByStatusAndClientEmail(eq(status), eq(pageable), eq(client.getEmail()));
        verify(orderRepository, never()).findByClientEmail(any(), any(Pageable.class));
    }

    //test getOrdersByEmployee
    @Test
    void getOrdersByEmployeeSuccess(){
        Page<Order> page = new PageImpl<>(List.of(order));
        Pageable pageable = PageRequest.of(0, 10);

        when(orderRepository.findByEmployeeEmail(employee.getEmail(), pageable)).thenReturn(page);
        when(modelMapper.map(any(), eq(OrderDTO.class))).thenReturn(orderDTO);

        Page<OrderDTO> result = orderService.getOrdersByEmployee(employee.getEmail(), pageable, null);

        assertThat(result).isNotEmpty();
        verify(orderRepository).findByEmployeeEmail(any(String.class), any(Pageable.class));
    }

    @Test
    void getOrdersByEmployeeStatusSuccess() {
        Page<Order> page = new PageImpl<>(List.of(order));
        Pageable pageable = PageRequest.of(0, 10);
        OrderStatus status = OrderStatus.NEW;

        when(orderRepository.findByStatusAndEmployeeEmail(status, pageable, employee.getEmail())).thenReturn(page);
        when(modelMapper.map(any(), eq(OrderDTO.class))).thenReturn(orderDTO);

        Page<OrderDTO> result = orderService.getOrdersByEmployee(employee.getEmail(), pageable, status);

        assertThat(result).isNotEmpty();

        verify(orderRepository).findByStatusAndEmployeeEmail(eq(status), eq(pageable), eq(employee.getEmail()));
        verify(orderRepository, never()).findByEmployeeEmail(any(), any(Pageable.class));
    }

    //test processCheckout
    @Test
    void processCheckoutSuccess() {
        CartItem cartItem = new CartItem();
        cartItem.setBook(book);
        cartItem.setQuantity(1);

        when(cartItemRepository.findAllByClientEmail(anyString())).thenReturn(List.of(cartItem));
        when(clientRepository.findByEmail(anyString())).thenReturn(Optional.of(client));
        when(bookRepository.findByName(anyString())).thenReturn(Optional.of(book));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        orderService.processCheckout("client@test.com");

        verify(cartItemRepository).deleteAllInBatch(anyList());
    }

    @Test
    void processCheckoutEmptyCart() {
        when(cartItemRepository.findAllByClientEmail(anyString())).thenReturn(List.of());

        assertThatThrownBy(() -> orderService.processCheckout(client.getEmail()))
                .isInstanceOf(IllegalStateException.class);

        verify(orderRepository, never()).save(any());
    }

    //test addOrder
    @Test
    void addOrderSuccess() {
        when(clientRepository.findByEmail(anyString())).thenReturn(Optional.of(client));
        when(bookRepository.findByName(anyString())).thenReturn(Optional.of(book));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(modelMapper.map(any(Order.class), eq(OrderDTO.class))).thenReturn(orderDTO);

        OrderDTO result = orderService.addOrder(orderDTO);

        assertThat(result).isNotNull();
        assertThat(client.getBalance()).isEqualByComparingTo("800");
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void addOrderInsufficientBalance() {
        client.setBalance(BigDecimal.valueOf(50)); // Менше ніж ціна книги (200)
        when(clientRepository.findByEmail(anyString())).thenReturn(Optional.of(client));
        when(bookRepository.findByName(anyString())).thenReturn(Optional.of(book));

        assertThatThrownBy(() -> orderService.addOrder(orderDTO))
                .isInstanceOf(InsufficientBalanceException.class);

        verify(orderRepository, never()).save(any());
    }
    //test assignOrderToEmployee
    @Test
    void assignOrderToEmployeeSuccess() {
        Employee employee = new Employee();
        employee.setEmail("emp@test.com");

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(employeeRepository.findByEmail("emp@test.com")).thenReturn(Optional.of(employee));

        orderService.assignOrderToEmployee(1L, "emp@test.com");

        assertThat(order.getStatus()).isEqualTo(OrderStatus.IN_PROGRESS);
        assertThat(order.getEmployee()).isEqualTo(employee);
    }

    @Test
    void assignOrderToEmployeeIllegalStateException() {
        Employee existingEmployee = new Employee();
        existingEmployee.setEmail("another@test.com");
        order.setEmployee(existingEmployee);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.assignOrderToEmployee(1L, "emp@test.com"))
                .isInstanceOf(IllegalStateException.class);

        verifyNoInteractions(employeeRepository);
    }

    //test cancelOrder
    @ParameterizedTest
    @ValueSource(strings = {"NEW", "IN_PROGRESS"})
    void cancelOrderSuccess(String status) {
        order.setStatus(OrderStatus.valueOf(status));

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.cancelOrder(client.getEmail(), 1L);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(client.getBalance()).isEqualByComparingTo("1200");
    }

    @Test
    void cancelOrderRuntimeException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(employee.getEmail(), 1L))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void cancelOrderIllegalStateException() {
        order.setStatus(OrderStatus.COMPLETED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(client.getEmail(), 1L))
                .isInstanceOf(IllegalStateException.class);

    }

    //test performOrder
    @Test
    void performOrderSuccess() {
        order.setStatus(OrderStatus.IN_PROGRESS);
        order.setEmployee(employee);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.performOrder(employee.getEmail(), 1L);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED);
    }

    @Test
    void performOrderIllegalStateException() {
        order.setStatus(OrderStatus.CANCELLED);
        order.setEmployee(employee);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.performOrder(employee.getEmail(), 1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @ParameterizedTest
    @CsvSource({
            "true, unknown@test.com",
            "false, wrong@test.com"
    })
    void performOrderEmployeeValidationThrowsRuntimeException(boolean isNull, String inputEmail) {
        if (isNull) {
            order.setEmployee(null);
        } else {
            Employee assignedEmp = new Employee();
            assignedEmp.setEmail("real_worker@test.com");
            order.setEmployee(assignedEmp);
        }

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.performOrder(inputEmail, 1L))
                .isInstanceOf(RuntimeException.class);
    }
}