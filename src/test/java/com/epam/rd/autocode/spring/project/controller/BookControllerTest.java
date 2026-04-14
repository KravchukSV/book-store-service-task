package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.conf.SecurityConfig;
import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.BookFilter;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@Import(SecurityConfig.class)
class BookControllerTest extends AbstractControllerTest{

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;
    @MockBean
    private EmployeeService employeeService;

    private BookDTO sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new BookDTO();
        sampleBook.setName("Clean Code");
        sampleBook.setDescription("Standard book description for testing purposes.");

        when(bookService.getAllGenres()).thenReturn(List.of("Programming"));
    }

    @Test
    @WithMockUser
    void books_ShouldReturnModelAndView() throws Exception {
        var page = new PageImpl<>(List.of(sampleBook), PageRequest.of(0, 9), 1);
        when(bookService.getAllBooks(any(BookFilter.class), any(), any())).thenReturn(page);

        mockMvc.perform(get("/books")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("books"))
                .andExpect(model().attributeExists("books", "languages", "genres"));
    }

    @Test
    @WithMockUser
    void detailsBooks_ShouldReturnDetailsView() throws Exception {
        when(bookService.getBookByName("Clean Code")).thenReturn(sampleBook);

        mockMvc.perform(get("/books/details/Clean Code")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("book-details"))
                .andExpect(model().attribute("book", sampleBook));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void showAddForm_AsEmployee_ShouldReturnForm() throws Exception {
        when(employeeService.getEmployeeByEmail(any())).thenReturn(new EmployeeDTO());

        mockMvc.perform(get("/books/add")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("book-form"))
                .andExpect(model().attributeExists("book", "user"));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void showAddForm_AsClient_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/books/add")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "employee@test.com", roles = "EMPLOYEE")
    void addBook_WithValidationErrors_ShouldReturnForm() throws Exception {
        when(employeeService.getEmployeeByEmail("employee@test.com")).thenReturn(new EmployeeDTO());

        MockMultipartFile mockFile = new MockMultipartFile(
                "imageFile",
                "",
                "application/octet-stream",
                new byte[0]
        );

        mockMvc.perform(multipart("/books/add")
                        .file(mockFile) // Обов'язково додаємо файл
                        .param("name", "Clean Code")
                        .param("author", "")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("book-form"))
                .andExpect(model().hasErrors())
                .andExpect(model().attributeExists("user"));

        verify(bookService, times(0)).addBook(any(BookDTO.class), any());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void addBook_Success_ShouldRedirect() throws Exception {
        MockMultipartFile mockFile = new MockMultipartFile(
                "imageFile",
                "",
                "application/octet-stream",
                new byte[0]
        );

        mockMvc.perform(multipart("/books/add")
                        .file(mockFile) // додаємо файл
                        .param("name", "Clean Code")
                        .param("author", "Robert Martin")
                        .param("genre", "Programming")
                        .param("price", "49.99")
                        .param("publicationDate", "2008-08-01")
                        .param("language", "ENGLISH")
                        .param("ageGroup", "ADULT")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));

        verify(bookService).addBook(any(BookDTO.class), any());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void deleteBook_ShouldRedirectToBooks() throws Exception {
        mockMvc.perform(delete("/books/delete/Clean Code")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));

        verify(bookService).deleteBookByName("Clean Code");
    }

    @Test
    @WithMockUser(username = "employee@test.com", roles = "EMPLOYEE")
    void showEditForm_ShouldReturnBookForm() throws Exception {
        String name = "Clean Code";
        when(bookService.getBookByName(name)).thenReturn(sampleBook);
        when(employeeService.getEmployeeByEmail("employee@test.com")).thenReturn(new EmployeeDTO());

        mockMvc.perform(get("/books/edit/{name}", name)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("book-form"))
                .andExpect(model().attribute("book", sampleBook))
                .andExpect(model().attributeExists("user"));

        verify(bookService).getBookByName(name);
    }

    @Test
    @WithMockUser(username = "employee@test.com", roles = "EMPLOYEE")
    void updateBook_Success_ShouldRedirectToDetails() throws Exception {
        String name = "Clean Code";

        MockMultipartFile mockFile = new MockMultipartFile(
                "imageFile",
                "",
                "application/octet-stream",
                new byte[0]
        );

        mockMvc.perform(multipart("/books/edit/{name}", name)
                        .file(mockFile) // Додаємо файл
                        .param("name", name)
                        .param("author", "Robert Martin")
                        .param("genre", "Programming")
                        .param("price", "55.00")
                        .param("publicationDate", "2008-08-01")
                        .param("language", "ENGLISH")
                        .param("ageGroup", "ADULT")
                        .param("description", "Updated description")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/details/" + name));

        verify(bookService).updateBookByName(eq(name), any(BookDTO.class), any());
    }

    @Test
    @WithMockUser(username = "employee@test.com", roles = "EMPLOYEE")
    void updateBook_WithValidationErrors_ShouldReturnForm() throws Exception {
        String name = "Clean Code";
        when(employeeService.getEmployeeByEmail("employee@test.com")).thenReturn(new EmployeeDTO());

        MockMultipartFile mockFile = new MockMultipartFile(
                "imageFile",
                "",
                "application/octet-stream",
                new byte[0]
        );

        mockMvc.perform(multipart("/books/edit/{name}", name)
                        .file(mockFile)
                        .param("name", name)
                        .param("author", "")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("book-form"))
                .andExpect(model().hasErrors())
                .andExpect(model().attributeExists("user"));

        verify(bookService, times(0)).updateBookByName(any(), any(), any());
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void showEditForm_AsClient_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/books/edit/Clean Code")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}