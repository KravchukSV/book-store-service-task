package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.BookFilter;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@Slf4j
@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final EmployeeService employeeService;

    @ModelAttribute
    public void addCommonAttributes(Model model) {
        model.addAttribute("languages", Language.values());
        model.addAttribute("ageGroups", AgeGroup.values());
        model.addAttribute("genres", bookService.getAllGenres());
    }

    @GetMapping
    public ModelAndView books(
            @RequestParam(name = "search", required = false) String search,
            @ModelAttribute("filter") BookFilter filter,
            @PageableDefault(page = 0, size = 9, sort = "name") Pageable pageable) {

        Page<BookDTO> bookPage = bookService.getAllBooks(filter, pageable, search);
        ModelAndView mav = new ModelAndView("books");
        mav.addObject("search", search);
        mav.addObject("books", bookPage.getContent());
        mav.addObject("currentPage", bookPage.getNumber());
        mav.addObject("totalPages", bookPage.getTotalPages());
        return mav;
    }

    @GetMapping("/details/{name}")
    public String detailsBooks(@PathVariable String name, Model model) {
        model.addAttribute("book", bookService.getBookByName(name));
        return "book-details";
    }

    @GetMapping("/add")
    public String showAddForm(Model model, Authentication authentication) {
        if (!model.containsAttribute("book")) {
            model.addAttribute("book", new BookDTO());
        }
        model.addAttribute("user", employeeService.getEmployeeByEmail(authentication.getName()));
        return "book-form";
    }

    @PostMapping("/add")
    public String addBook(@Valid @ModelAttribute("book") BookDTO bookDTO,
                          BindingResult bindingResult,
                          Authentication authentication,
                          Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", employeeService.getEmployeeByEmail(authentication.getName()));
            return "book-form";
        }
        bookService.addBook(bookDTO);
        return "redirect:/books";
    }

    @GetMapping("/edit/{name}")
    public String showEditForm(@PathVariable String name, Model model, Authentication authentication) {
        model.addAttribute("book", bookService.getBookByName(name));
        model.addAttribute("user", employeeService.getEmployeeByEmail(authentication.getName()));
        return "book-form";
    }

    @PostMapping("/edit/{name}")
    public String updateBook(@PathVariable String name,
                             @Valid @ModelAttribute("book") BookDTO bookDTO,
                             BindingResult bindingResult,
                             Authentication authentication,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", employeeService.getEmployeeByEmail(authentication.getName()));
            return "book-form";
        }

        bookService.updateBookByName(name, bookDTO);
        return "redirect:/books/details/" + name;
    }

    @DeleteMapping("/delete/{name}")
    public String deleteBook(@PathVariable String name) {
        bookService.deleteBookByName(name);
        return "redirect:/books";
    }
}
