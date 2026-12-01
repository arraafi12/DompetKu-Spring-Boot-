package com.dompetku.controller;

import com.dompetku.service.TransactionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final TransactionService transactionService;

    public HomeController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/")
    public String home(Model model, HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        System.out.println("HOME SESSION USER ID: " + userId);

        if (userId == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "totalIncome",
                transactionService.getTotalIncome(userId)
        );

        model.addAttribute(
                "totalExpense",
                transactionService.getTotalExpense(userId)
        );

        model.addAttribute(
                "balance",
                transactionService.getBalance(userId)
        );

        model.addAttribute(
                "transactions",
                transactionService.getAllTransactions(userId)
        );

        model.addAttribute(
                "userName",
                session.getAttribute("userName")
        );

        return "index";
    }
}