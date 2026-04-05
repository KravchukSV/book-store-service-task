package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookFilter;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ModelAndView books(
            @RequestParam(name = "search", required = false) String search,
            @ModelAttribute("filter") BookFilter filter,
            @PageableDefault(page = 0, size = 9, sort = "name") Pageable pageable) {

        Page<BookDTO> bookPage = bookService.getAllBooks(filter, pageable, search);

        ModelAndView mav = new ModelAndView("books");

        mav.addObject("search", search);

        mav.addObject("filter", filter);

        mav.addObject("genres", bookService.getAllGenres());
        mav.addObject("ageGroups", AgeGroup.values());

        mav.addObject("books", bookPage.getContent());
        mav.addObject("currentPage", bookPage.getNumber());
        mav.addObject("totalPages", bookPage.getTotalPages());

        return mav;
    }

    @GetMapping("/details/{name}")
    public ModelAndView detailsBooks(
            @PathVariable String name){
        ModelAndView mav = new ModelAndView("book-details");
        BookDTO book = bookService.getBookByName(name);
        mav.addObject("book", book);
        return mav;
    }

}
