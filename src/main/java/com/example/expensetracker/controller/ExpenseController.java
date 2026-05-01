package com.example.expensetracker.controller;

import com.example.expensetracker.model.Expense;
import com.example.expensetracker.repository.ExpenseRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ExpenseController {

    private final ExpenseRepository repo;

    public ExpenseController(ExpenseRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String category,
                       Model model) {

        List<Expense> expenses = repo.findAll();

        // Filter by keyword
        if (keyword != null && !keyword.isEmpty()) {
            expenses = expenses.stream()
                    .filter(e -> e.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                    .toList();
        }

        // Filter by category
        if (category != null && !category.isEmpty()) {
            expenses = expenses.stream()
                    .filter(e -> e.getCategory().equalsIgnoreCase(category))
                    .toList();
        }

        double total = expenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();

        model.addAttribute("expenses", expenses);
        model.addAttribute("total", total);
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);

        return "index";
    }

    @PostMapping("/add")
    public String addExpense(@RequestParam String title,
                             @RequestParam double amount,
                             @RequestParam String category) {

        Expense e = new Expense();
        e.setTitle(title);
        e.setAmount(amount);
        e.setCategory(category);

        repo.save(e);

        return "redirect:/";
    }

    @GetMapping("/delete/{id}")
    public String deleteExpense(@PathVariable Long id) {
        repo.deleteById(id);
        return "redirect:/";
    }
}