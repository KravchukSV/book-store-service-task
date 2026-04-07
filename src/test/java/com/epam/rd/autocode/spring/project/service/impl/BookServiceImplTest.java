package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookServiceImplTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookRepository bookRepository;

    @Test
    void addBook_success() {
        BookDTO dto = new BookDTO();
        dto.setName("Book A");
        dto.setPrice(BigDecimal.valueOf(50));

        BookDTO result = bookService.addBook(dto);

        assertNotNull(result);
        assertEquals("Book A", result.getName());
        assertEquals(1, bookRepository.count());
    }

    @Test
    void addBook_duplicate() {
        Book book = new Book();
        book.setName("Book A");
        book.setPrice(BigDecimal.TEN);
        bookRepository.save(book);

        BookDTO dto = new BookDTO();
        dto.setName("Book A");

        assertThrows(AlreadyExistException.class,
                () -> bookService.addBook(dto));
    }
}
