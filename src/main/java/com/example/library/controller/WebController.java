package com.example.library.controller;

import com.example.library.service.BookService;
import com.example.library.service.BorrowingService;
import com.example.library.service.PatronService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    private final BookService bookService;
    private final PatronService patronService;
    private final BorrowingService borrowingService;

    public WebController(BookService bookService, PatronService patronService,
                         BorrowingService borrowingService) {
        this.bookService = bookService;
        this.patronService = patronService;
        this.borrowingService = borrowingService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalBooks", bookService.countAllBooks());
        model.addAttribute("availableBooks", bookService.countAvailableBooks());
        model.addAttribute("totalPatrons", patronService.countAllPatrons());
        model.addAttribute("activeBorrowings", borrowingService.countActiveBorrowings());
        model.addAttribute("overdueBorrowings", borrowingService.countOverdueBorrowings());
        model.addAttribute("recentBorrowings", borrowingService.getAllBorrowings()
                .stream()
                .sorted((a, b) -> b.getBorrowDate().compareTo(a.getBorrowDate()))
                .limit(5)
                .toList());
        return "dashboard";
    }
}