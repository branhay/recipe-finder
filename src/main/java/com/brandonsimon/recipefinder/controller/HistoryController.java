package com.brandonsimon.recipefinder.controller;

import com.brandonsimon.recipefinder.service.SearchHistoryService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HistoryController {

    private final SearchHistoryService historyService;

    public HistoryController(SearchHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/history")
    public String history(@AuthenticationPrincipal UserDetails user, Model model) {
        model.addAttribute("entries", historyService.recent(user.getUsername()));
        return "history";
    }

    @PostMapping("/history/{id}/delete")
    public String deleteOne(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        historyService.deleteEntry(user.getUsername(), id);
        return "redirect:/history";
    }

    @PostMapping("/history/clear")
    public String clear(@AuthenticationPrincipal UserDetails user, RedirectAttributes redirect) {
        historyService.clear(user.getUsername());
        redirect.addFlashAttribute("message", "Search history cleared.");
        return "redirect:/history";
    }
}
