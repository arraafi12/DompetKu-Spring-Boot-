package com.dompetku.controller;

import com.dompetku.entity.Transaction;
import com.dompetku.service.TransactionService;

import jakarta.servlet.http.HttpSession;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/transactions")
    public String getAllTransactions(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            Model model,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        List<Transaction> allTransactions =
                transactionService.getAllTransactions(userId);

        List<Transaction> transactions = allTransactions.stream()
                .filter(t -> keyword == null || keyword.isBlank()
                        || (t.getDescription() != null
                        && t.getDescription().toLowerCase()
                        .contains(keyword.toLowerCase()))
                        || t.getCategory().toLowerCase()
                        .contains(keyword.toLowerCase()))
                .filter(t -> type == null || type.isBlank()
                        || t.getType().equals(type))
                .filter(t -> category == null || category.isBlank()
                        || t.getCategory().equals(category))
                .filter(t -> startDate == null
                        || !t.getTransactionDate().isBefore(startDate))
                .filter(t -> endDate == null
                        || !t.getTransactionDate().isAfter(endDate))
                .collect(Collectors.toList());

        List<String> categories = allTransactions.stream()
                .map(Transaction::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        model.addAttribute("transactions", transactions);
        model.addAttribute("categories", categories);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "transactions";
    }

    @GetMapping("/transactions/new")
    public String showForm(Model model, HttpSession session) {

        if (session.getAttribute("userId") == null) {
            return "redirect:/login";
        }

        model.addAttribute("transaction", new Transaction());

        return "transaction-form";
    }

    @GetMapping("/transactions/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        return transactionService.getTransactionById(id, userId)
                .map(transaction -> {
                    model.addAttribute("transaction", transaction);
                    return "transaction-form";
                })
                .orElse("redirect:/transactions");
    }

    @PostMapping("/transactions/save")
    public String saveTransaction(
            @ModelAttribute Transaction transaction,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        transactionService.saveTransaction(transaction, userId);

        return "redirect:/transactions";
    }

    @GetMapping("/transactions/delete/{id}")
    public String deleteTransaction(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        try {
            transactionService.deleteTransaction(id, userId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Transaksi berhasil dihapus."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Transaksi tidak ditemukan atau Anda tidak memiliki izin untuk menghapusnya."
            );
        }

        return "redirect:/transactions";
    }
}