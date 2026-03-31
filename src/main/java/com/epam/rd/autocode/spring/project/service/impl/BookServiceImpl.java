package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    public BookServiceImpl(BookRepository bookRepository, ModelMapper modelMapper) {
        this.bookRepository = bookRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll()
                .stream().map(book -> modelMapper.map(book, BookDTO.class)).toList();
    }

    @Override
    public BookDTO getBookByName(String name) {
        return modelMapper.map(bookRepository.findByName(name).orElseThrow(NotFoundException::new), BookDTO.class);
    }

    @Override
    @Transactional
    public BookDTO updateBookByName(String name, BookDTO bookDTO) {
        if (!name.equals(bookDTO.getName())) {
            if (bookRepository.findByName(bookDTO.getName()).isPresent()) {
                throw new AlreadyExistException();
            }
        }
        return bookRepository.findByName(name)
                .map(existingBook -> {
                    Book updateBook = modelMapper.map(bookDTO, Book.class);
                    updateBook.setId(existingBook.getId());
                    return modelMapper.map(bookRepository.save(updateBook), BookDTO.class);
                })
                .orElseThrow(NotFoundException::new);
    }

    @Override
    @Transactional
    public void deleteBookByName(String name) {
        Optional<Book> bookOptional = bookRepository.findByName(name);
        bookOptional.orElseThrow(NotFoundException::new);
        bookRepository.delete(bookOptional.get());
    }

    @Override
    @Transactional
    public BookDTO addBook(BookDTO book) {
        if (bookRepository.findByName(book.getName()).isPresent()) {
            throw new AlreadyExistException();
        }
        return modelMapper.map(bookRepository.save(modelMapper.map(book, Book.class)), BookDTO.class);
    }
}
