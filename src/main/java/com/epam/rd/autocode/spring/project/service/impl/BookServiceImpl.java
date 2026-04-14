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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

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
    public BookDTO updateBookByName(String name, BookDTO bookDTO, MultipartFile imageFile) { // Додано параметр
        log.info("Attempting to update book: '{}'", name);

        Book existingBook = bookRepository.findByName(name)
                .orElseThrow(NotFoundException::new);

        if (!name.equals(bookDTO.getName())) {
            if (bookRepository.findByName(bookDTO.getName()).isPresent()) {
                throw new AlreadyExistException();
            }
        }

        Book updateBook = modelMapper.map(bookDTO, Book.class);
        updateBook.setId(existingBook.getId());

        // Якщо прийшло нове фото — зберігаємо його, інакше залишаємо старе
        if (imageFile != null && !imageFile.isEmpty()) {
            updateBook.setImageUrl(saveImage(imageFile, bookDTO.getName()));
        } else {
            updateBook.setImageUrl(existingBook.getImageUrl());
        }

        Book saved = bookRepository.save(updateBook);
        return modelMapper.map(saved, BookDTO.class);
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
    public BookDTO addBook(BookDTO bookDTO, MultipartFile imageFile) {
        log.info("Adding new book: '{}'", bookDTO.getName());

        if (bookRepository.findByName(bookDTO.getName()).isPresent()) {
            log.warn("Addition failed: Book '{}' already exists", bookDTO.getName());
            throw new AlreadyExistException();
        }

        Book book = modelMapper.map(bookDTO, Book.class);

        if (imageFile != null && !imageFile.isEmpty()) {
            book.setImageUrl(saveImage(imageFile, bookDTO.getName()));
        }

        Book savedBook = bookRepository.save(book);
        log.info("Book '{}' added with ID: {}", savedBook.getName(), savedBook.getId());
        return modelMapper.map(savedBook, BookDTO.class);
    }

    @Override
    public List<String> getAllGenres() {
        return bookRepository.findAllGenres();
    }


    private String saveImage(MultipartFile file, String bookName) {
        try {
            String uploadDir = "uploads/books";
            Path copyLocation = Paths.get(uploadDir);

            if (!Files.exists(copyLocation)) {
                Files.createDirectories(copyLocation);
            }

            String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
            String fileName = bookName.replaceAll("[^a-zA-Z0-9]", "_") + extension;

            Path targetPath = copyLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/books/" + fileName;
        } catch (IOException e) {
            log.error("Failed to store file", e);
            throw new RuntimeException("Could not store image. Please try again!");
        }
    }
}