package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.BookFilter;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.specification.BookSpecification;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    public BookServiceImpl(BookRepository bookRepository, ModelMapper modelMapper) {
        this.bookRepository = bookRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public Page<BookDTO> getAllBooks(BookFilter filter, Pageable pageable, String search) {
        log.debug("Fetching books with search: '{}', filters: {}", search, filter);

        Specification<Book> spec = Specification.where(BookSpecification.filterBy(filter));

        if (search != null && !search.trim().isEmpty()) {
            spec = spec.and(BookSpecification.searchByKeyword(search));
        }

        Page<Book> bookPage = bookRepository.findAll(spec, pageable);

        log.info("Successfully retrieved {} books from total of {}",
                bookPage.getNumberOfElements(), bookPage.getTotalElements());

        return bookPage.map(book -> modelMapper.map(book, BookDTO.class));
    }

    @Override
    public BookDTO getBookByName(String name) {
        log.debug("Searching for book with name: '{}'", name);
        return bookRepository.findByName(name)
                .map(book -> modelMapper.map(book, BookDTO.class))
                .orElseThrow(() -> {
                    log.warn("Book with name '{}' not found", name);
                    return new NotFoundException();
                });
    }

    @Override
    @Transactional
    public BookDTO updateBookByName(String name, BookDTO bookDTO) {
        log.info("Attempting to update book: '{}'", name);

        if (!name.equals(bookDTO.getName())) {
            if (bookRepository.findByName(bookDTO.getName()).isPresent()) {
                log.warn("Update failed: Book with name '{}' already exists", bookDTO.getName());
                throw new AlreadyExistException();
            }
        }

        return bookRepository.findByName(name)
                .map(existingBook -> {
                    Book updateBook = modelMapper.map(bookDTO, Book.class);
                    updateBook.setId(existingBook.getId());
                    Book saved = bookRepository.save(updateBook);
                    log.info("Book '{}' updated successfully", name);
                    return modelMapper.map(saved, BookDTO.class);
                })
                .orElseThrow(() -> {
                    log.error("Update failed: Book '{}' not found", name);
                    return new NotFoundException();
                });
    }

    @Override
    @Transactional
    public void deleteBookByName(String name) {
        log.info("Request to delete book: '{}'", name);
        Book book = bookRepository.findByName(name)
                .orElseThrow(() -> {
                    log.warn("Deletion failed: Book '{}' not found", name);
                    return new NotFoundException();
                });
        bookRepository.delete(book);
        log.info("Book '{}' deleted successfully", name);
    }

    @Override
    @Transactional
    public BookDTO addBook(BookDTO bookDTO) {
        log.info("Adding new book: '{}'", bookDTO.getName());

        if (bookRepository.findByName(bookDTO.getName()).isPresent()) {
            log.warn("Addition failed: Book '{}' already exists", bookDTO.getName());
            throw new AlreadyExistException();
        }

        Book savedBook = bookRepository.save(modelMapper.map(bookDTO, Book.class));
        log.info("Book '{}' added with ID: {}", savedBook.getName(), savedBook.getId());
        return modelMapper.map(savedBook, BookDTO.class);
    }

    @Override
    public List<String> getAllGenres() {
        return bookRepository.findAllGenres();
    }
}