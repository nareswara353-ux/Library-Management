package com.example.library.controller;

import com.example.library.service.BookService;
import com.example.library.service.BorrowingService;
import com.example.library.service.PatronService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/borrowings")
public class BorrowingWebController {

    private final BorrowingService borrowingService;
    private final BookService bookService;
    private final PatronService patronService;

    public BorrowingWebController(BorrowingService borrowingService,
                                   BookService bookService,
                                   PatronService patronService) {
        this.borrowingService = borrowingService;
        this.bookService = bookService;
        this.patronService = patronService;
    }

    @GetMapping
    public String listBorrowings(Model model) {
        model.addAttribute("borrowings", borrowingService.getAllBorrowings());
        return "borrowing/list";
    }

    @GetMapping("/new")
    public String showBorrowForm(Model model) {
        model.addAttribute("availableBooks", bookService.getAvailableBooks());
        model.addAttribute("patrons", patronService.getAllPatrons());
        return "borrowing/form";
    }

    @PostMapping("/borrow")
    public String processBorrow(@RequestParam Long bookId,
                                 @RequestParam Long patronId,
                                 RedirectAttributes redirectAttributes) {
        try {
            borrowingService.borrowBook(bookId, patronId);
            redirectAttributes.addFlashAttribute("successMessage", "Peminjaman berhasil dicatat!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/borrowings/new";
        }
        return "redirect:/borrowings";
    }

    @GetMapping("/return/{id}")
    public String processReturn(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            borrowingService.returnBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Buku berhasil dikembalikan!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/borrowings";
    }

    @GetMapping("/overdue")
    public String listOverdue(Model model) {
        model.addAttribute("overdueBorrowings", borrowingService.getOverdueBorrowings());
        return "borrowing/overdue";
    }
}