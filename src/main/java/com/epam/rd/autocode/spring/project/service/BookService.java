package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.BookFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface BookService {

    Page<BookDTO> getAllBooks(BookFilter filter, Pageable pageable, String search);

    BookDTO getBookByName(String name);

    BookDTO updateBookByName(String name, BookDTO book, MultipartFile imageFile);

    void deleteBookByName(String name);

    BookDTO addBook(BookDTO book, MultipartFile imageFile);

    Object getAllGenres();
}
