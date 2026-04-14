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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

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
        String sortString = pageable.getSort().toString()
                .replace(": ", ",")
                .toLowerCase();
        mav.addObject("sort", sortString);
        return mav;
    }

    @GetMapping("/details/{name}")
    public ModelAndView detailsBooks(@PathVariable String name) {
        ModelAndView mav = new ModelAndView("book-details");
        mav.addObject("book", bookService.getBookByName(name));
        return mav;
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/add")
    public ModelAndView showAddForm(Authentication authentication) {
        ModelAndView mav = new ModelAndView("book-form");
        mav.addObject("book", new BookDTO());
        mav.addObject("user", employeeService.getEmployeeByEmail(authentication.getName()));
        return mav;
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/add")
    public ModelAndView addBook(@Valid @ModelAttribute("book") BookDTO bookDTO,
                                BindingResult bindingResult,
                                @RequestParam("imageFile") MultipartFile imageFile,
                                Authentication authentication) {
        if (bindingResult.hasErrors()) {
            ModelAndView mav = new ModelAndView("book-form");
            mav.addObject("user", employeeService.getEmployeeByEmail(authentication.getName()));
            return mav;
        }

        bookService.addBook(bookDTO, imageFile);
        return new ModelAndView("redirect:/books");
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/edit/{name}")
    public ModelAndView showEditForm(@PathVariable String name, Authentication authentication) {
        ModelAndView mav = new ModelAndView("book-form");
        mav.addObject("book", bookService.getBookByName(name));
        mav.addObject("user", employeeService.getEmployeeByEmail(authentication.getName()));
        return mav;
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/edit/{name}")
    public ModelAndView updateBook(@PathVariable String name,
                                   @Valid @ModelAttribute("book") BookDTO bookDTO,
                                   BindingResult bindingResult,
                                   @RequestParam("imageFile") MultipartFile imageFile,
                                   Authentication authentication) {
        if (bindingResult.hasErrors()) {
            ModelAndView mav = new ModelAndView("book-form");
            mav.addObject("user", employeeService.getEmployeeByEmail(authentication.getName()));
            return mav;
        }

        bookService.updateBookByName(name, bookDTO, imageFile);

        return new ModelAndView("redirect:/books/details/" + name);
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @DeleteMapping("/delete/{name}")
    public ModelAndView deleteBook(@PathVariable String name) {
        bookService.deleteBookByName(name);
        return new ModelAndView("redirect:/books");
    }
}