package com.example.library.controller;

import com.example.library.entity.Patron;
import com.example.library.service.PatronService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/patrons")
public class PatronWebController {

    private final PatronService patronService;

    public PatronWebController(PatronService patronService) {
        this.patronService = patronService;
    }

    @GetMapping
    public String listPatrons(Model model) {
        model.addAttribute("patrons", patronService.getAllPatrons());
        return "patron/list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("patron", new Patron());
        model.addAttribute("formTitle", "Tambah Anggota Baru");
        return "patron/form";
    }

    @PostMapping("/save")
    public String savePatron(@ModelAttribute Patron patron, RedirectAttributes redirectAttributes) {
        patronService.savePatron(patron);
        redirectAttributes.addFlashAttribute("successMessage", "Anggota berhasil disimpan!");
        return "redirect:/patrons";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Patron patron = patronService.getPatronById(id)
                .orElseThrow(() -> new RuntimeException("Anggota tidak ditemukan"));
        model.addAttribute("patron", patron);
        model.addAttribute("formTitle", "Edit Anggota");
        return "patron/form";
    }

    @GetMapping("/delete/{id}")
    public String deletePatron(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        patronService.deletePatron(id);
        redirectAttributes.addFlashAttribute("successMessage", "Anggota berhasil dihapus!");
        return "redirect:/patrons";
    }
}