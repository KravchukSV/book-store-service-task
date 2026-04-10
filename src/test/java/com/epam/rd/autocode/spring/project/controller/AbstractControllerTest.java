package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.CartItemService;
import org.springframework.boot.test.mock.mockito.MockBean;

public abstract class AbstractControllerTest {

    @MockBean
    protected ClientRepository clientRepository;

    @MockBean
    protected CartItemService cartItemService;

}
