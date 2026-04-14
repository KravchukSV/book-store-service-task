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
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
        MockMultipartFile mockFile = new MockMultipartFile(
                "imageFile",
                "test.jpg",
                "image/jpeg",
                "test data".getBytes()
        );

        when(bookRepository.findByName(bookName)).thenReturn(Optional.of(book));
        when(modelMapper.map(any(), eq(Book.class))).thenReturn(book);
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        when(modelMapper.map(any(), eq(BookDTO.class))).thenReturn(bookDTO);

        BookDTO result = bookService.updateBookByName(bookName, bookDTO, mockFile);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(bookName);

        verify(bookRepository).save(any(Book.class));
    }
    @Test
    void updateBookIsPresent() {
        String oldName = "Old Title";
        bookDTO.setName("New Title");

        when(bookRepository.findByName(oldName)).thenReturn(Optional.of(book));

        when(bookRepository.findByName("New Title")).thenReturn(Optional.empty());

        when(modelMapper.map(any(), eq(Book.class))).thenReturn(book);
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        when(modelMapper.map(any(), eq(BookDTO.class))).thenReturn(bookDTO);

        BookDTO result = bookService.updateBookByName(oldName, bookDTO, null);

        assertThat(result).isNotNull();
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void updateBookAlreadyExistException() {
        String oldName = "Old Title";
        bookDTO.setName("New Title");

        when(bookRepository.findByName(oldName)).thenReturn(Optional.of(new Book()));
        when(bookRepository.findByName("New Title")).thenReturn(Optional.of(new Book()));

        assertThatThrownBy(() -> bookService.updateBookByName(oldName, bookDTO, null))
                .isInstanceOf(AlreadyExistException.class);

        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBookNotFoundException() {
        String oldName = "Old Title";
        bookDTO.setName("New Title");

        when(bookRepository.findByName(oldName)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.updateBookByName(oldName, bookDTO, null))
                .isInstanceOf(NotFoundException.class);

        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBookWithEmptyFileShouldNotUpdateImage() {
        String name = "Clean Code";
        MockMultipartFile emptyFile = new MockMultipartFile(
                "imageFile", "test.jpg", "image/jpeg", new byte[0]
        );

        when(bookRepository.findByName(name)).thenReturn(Optional.of(book));
        when(modelMapper.map(any(BookDTO.class), eq(Book.class))).thenReturn(book);
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        when(modelMapper.map(any(Book.class), eq(BookDTO.class))).thenReturn(bookDTO);

        bookService.updateBookByName(name, bookDTO, emptyFile);

        verify(bookRepository).save(any(Book.class));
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

        BookDTO result = bookService.addBook(bookDTO, null);

        assertThat(result)
                .isNotNull()
                .isEqualTo(bookDTO);

        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void addBookAlreadyExistException() {
        when(bookRepository.findByName(bookDTO.getName())).thenReturn(Optional.of(book));

        assertThatThrownBy(() -> bookService.addBook(bookDTO, null))
                .isInstanceOf(AlreadyExistException.class);

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void addBookWithFileSuccess() {
        MockMultipartFile file = new MockMultipartFile(
                "imageFile", "cover.jpg", "image/jpeg", "some-image-data".getBytes()
        );

        when(bookRepository.findByName(bookDTO.getName())).thenReturn(Optional.empty());
        when(modelMapper.map(any(), eq(Book.class))).thenReturn(book);
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        when(modelMapper.map(any(), eq(BookDTO.class))).thenReturn(bookDTO);

        bookService.addBook(bookDTO, file);

        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void addBook_WithEmptyFile_ShouldNotSaveImage() {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "imageFile", "empty.jpg", "image/jpeg", new byte[0]
        );

        when(bookRepository.findByName(bookDTO.getName())).thenReturn(Optional.empty());
        when(modelMapper.map(any(), eq(Book.class))).thenReturn(book);
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        when(modelMapper.map(any(), eq(BookDTO.class))).thenReturn(bookDTO);

        bookService.addBook(bookDTO, emptyFile);

        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void saveImage_ShouldCreateDirectory_WhenItDoesNotExist() throws Exception {
        String bookName = "Test Book";
        bookDTO.setName(bookName);

        MockMultipartFile file = new MockMultipartFile(
                "imageFile", "test.jpg", "image/jpeg", "content".getBytes()
        );

        when(bookRepository.findByName(bookName)).thenReturn(Optional.empty());

        Book realBook = new Book();
        when(modelMapper.map(any(BookDTO.class), eq(Book.class))).thenReturn(realBook);

        when(bookRepository.save(any(Book.class))).thenReturn(realBook);
        when(modelMapper.map(any(Book.class), eq(BookDTO.class))).thenReturn(bookDTO);

        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.exists(any(Path.class))).thenReturn(false);
            mockedFiles.when(() -> Files.createDirectories(any(Path.class))).thenReturn(null);
            mockedFiles.when(() -> Files.copy(any(InputStream.class), any(Path.class), any(StandardCopyOption.class)))
                    .thenReturn(0L);

            bookService.addBook(bookDTO, file);

            mockedFiles.verify(() -> Files.createDirectories(any(Path.class)), times(1));
        }
    }

    @Test
    void saveImage_ShouldThrowRuntimeException_WhenIOExceptionOccurs() throws Exception {
        String bookName = "ErrorBook";
        MockMultipartFile file = new MockMultipartFile(
                "imageFile", "test.jpg", "image/jpeg", "content".getBytes()
        );

        when(bookRepository.findByName(any())).thenReturn(Optional.empty());
        when(modelMapper.map(any(), eq(Book.class))).thenReturn(new Book());

        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.exists(any(Path.class))).thenReturn(true);

            mockedFiles.when(() -> Files.copy(any(InputStream.class), any(Path.class), any(StandardCopyOption.class)))
                    .thenThrow(new IOException("Disk full or access denied"));

            RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                bookService.addBook(bookDTO, file);
            });

            assertThat(exception.getMessage()).isEqualTo("Could not store image. Please try again!");
        }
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
