package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.BookFilter;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    private final String bookName = "Test Book";
    private Book book;
    private BookDTO bookDTO;

    @BeforeEach
    void setUp() {
        book = new Book();
        book.setName(bookName);

        bookDTO = new BookDTO();
        bookDTO.setName(bookName);
    }


    //test getAllBooks
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "Java"})
    void getAllBooks(String search) {
        Page<Book> page = new PageImpl<>(List.of(book));
        BookFilter filter = new BookFilter(null, null, null, null, null, null, null, null);

        when(bookRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(modelMapper.map(any(), eq(BookDTO.class))).thenReturn(bookDTO);

        Page<BookDTO> result = bookService.getAllBooks(filter, PageRequest.of(0, 10), search);

        assertThat(result).isNotEmpty();
        verify(bookRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    //test getBookByName
    @Test
    void getBookByNameSuccess() {
        when(bookRepository.findByName(bookName)).thenReturn(Optional.of(book));
        when(modelMapper.map(any(), eq(BookDTO.class))).thenReturn(bookDTO);

        BookDTO result = bookService.getBookByName(bookName);

        assertThat(result)
                .isNotNull()
                .extracting(BookDTO::getName)
                .isEqualTo(bookName);

        verify(bookRepository).findByName(bookName);
    }

    @Test
    void getBookByNameNotFound() {
        when(bookRepository.findByName("Not Found")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookByName("Not Found"))
                .isInstanceOf(NotFoundException.class);
    }

    //test updateBookByName
    @Test
    void updateBookSuccess() {
        when(bookRepository.findByName(bookName)).thenReturn(Optional.of(book));
        when(modelMapper.map(any(), eq(Book.class))).thenReturn(book);
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        when(modelMapper.map(any(), eq(BookDTO.class))).thenReturn(bookDTO);

        BookDTO result = bookService.updateBookByName(bookName, bookDTO);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(bookName);

        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void updateBookAlreadyExistException() {
        String oldName = "Old Title";
        bookDTO.setName("New Title");

        when(bookRepository.findByName("New Title")).thenReturn(Optional.of(new Book()));

        assertThatThrownBy(() -> bookService.updateBookByName(oldName, bookDTO))
                .isInstanceOf(AlreadyExistException.class);

        verify(bookRepository, never()).save(any());

    }

    @Test
    void updateBookNotFoundException() {
        String oldName = "Old Title";
        bookDTO.setName("New Title");

        when(bookRepository.findByName("New Title")).thenReturn(Optional.empty());
        when(bookRepository.findByName(oldName)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.updateBookByName(oldName, bookDTO))
                .isInstanceOf(NotFoundException.class);

        verify(bookRepository, never()).save(any());
    }

    //test deleteBookByName
    @Test
    void deleteBookSuccess() {
        when(bookRepository.findByName(bookName)).thenReturn(Optional.of(book));

        bookService.deleteBookByName(bookName);

        verify(bookRepository).delete(book);
    }

    @Test
    void deleteBookNotFound() {
        when(bookRepository.findByName(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.deleteBookByName("Unknown"))
                .isInstanceOf(NotFoundException.class);
        verify(bookRepository, never()).delete(any(Book.class));
    }

    //test addBook
    @Test
    void addBookSuccess() {
        when(bookRepository.findByName(bookDTO.getName())).thenReturn(Optional.empty());
        when(modelMapper.map(any(), eq(Book.class))).thenReturn(book);
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        when(modelMapper.map(any(), eq(BookDTO.class))).thenReturn(bookDTO);

        BookDTO result = bookService.addBook(bookDTO);

        assertThat(result)
                .isNotNull()
                .isEqualTo(bookDTO);

        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void addBookAlreadyExistException() {
        when(bookRepository.findByName(bookDTO.getName())).thenReturn(Optional.of(book));

        assertThatThrownBy(() -> bookService.addBook(bookDTO))
                .isInstanceOf(AlreadyExistException.class);

        verify(bookRepository, never()).save(any(Book.class));
    }

    //test getAllGenres
    @Test
    void getAllGenresSuccess() {
        List<String> genres = new ArrayList<>(Set.of("A", "B"));
        when(bookRepository.findAllGenres()).thenReturn(genres);
        List<String> result = bookService.getAllGenres();
        assertThat(result).isNotEmpty().isEqualTo(genres);
    }
}
