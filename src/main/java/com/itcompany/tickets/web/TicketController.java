package com.itcompany.tickets.web;

import com.itcompany.tickets.model.Priority;
import com.itcompany.tickets.model.Status;
import com.itcompany.tickets.model.Technician;
import com.itcompany.tickets.model.Ticket;
import com.itcompany.tickets.service.TicketSchedulingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Controller
public class TicketController {
    private final TicketSchedulingService service;

    public TicketController(TicketSchedulingService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        var tickets = service.listTickets();
        var technicians = service.listTechnicians();
        Map<String, String> technicianNames = technicians.stream()
                .collect(Collectors.toMap(Technician::getId, Technician::getName));

        model.addAttribute("tickets", tickets);
        model.addAttribute("technicians", technicians);
        model.addAttribute("technicianNames", technicianNames);
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("totalTickets", tickets.size());
        model.addAttribute("openTickets", countTickets(tickets, Status.OPEN));
        model.addAttribute("activeTickets",
                countTickets(tickets, Status.SCHEDULED) + countTickets(tickets, Status.IN_PROGRESS));
        model.addAttribute("resolvedTickets",
                countTickets(tickets, Status.RESOLVED) + countTickets(tickets, Status.CLOSED));
        return "dashboard";
    }

    @PostMapping("/tickets")
    @PreAuthorize("hasRole('ADMIN')")
    public String createTicket(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam String category,
            @RequestParam String requester,
            @RequestParam Priority priority,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime requestedAt,
            RedirectAttributes redirectAttributes) {
        try {
            service.createTicket(title, description, category, requester, priority, requestedAt);
            redirectAttributes.addFlashAttribute("success", "Ticket created.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/technicians")
    @PreAuthorize("hasRole('ADMIN')")
    public String addTechnician(
            @RequestParam String name,
            @RequestParam(defaultValue = "") String skills,
            @RequestParam int maxConcurrentTickets,
            RedirectAttributes redirectAttributes) {
        try {
            var skillList = Arrays.stream(skills.split(","))
                    .map(String::trim)
                    .filter(skill -> !skill.isEmpty())
                    .toList();
            service.addTechnician(name, skillList, maxConcurrentTickets);
            redirectAttributes.addFlashAttribute("success", "Technician added.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/tickets/{id}/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    public String scheduleTicket(@PathVariable String id, RedirectAttributes redirectAttributes) {
        return performAction(() -> service.scheduleTicket(id), "Ticket scheduled.", redirectAttributes);
    }

    @PostMapping("/tickets/{id}/start")
    @PreAuthorize("hasRole('ADMIN')")
    public String startTicket(@PathVariable String id, RedirectAttributes redirectAttributes) {
        return performAction(() -> service.startTicket(id), "Ticket started.", redirectAttributes);
    }

    @PostMapping("/tickets/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public String resolveTicket(@PathVariable String id, RedirectAttributes redirectAttributes) {
        return performAction(() -> service.resolveTicket(id), "Ticket resolved.", redirectAttributes);
    }

    @PostMapping("/tickets/{id}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public String closeTicket(@PathVariable String id, RedirectAttributes redirectAttributes) {
        return performAction(() -> service.closeTicket(id), "Ticket closed.", redirectAttributes);
    }

    private String performAction(
            Supplier<Ticket> action,
            String successMessage,
            RedirectAttributes redirectAttributes) {
        try {
            action.get();
            redirectAttributes.addFlashAttribute("success", successMessage);
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    private long countTickets(Iterable<Ticket> tickets, Status status) {
        long count = 0;
        for (Ticket ticket : tickets) {
            if (ticket.getStatus() == status) {
                count++;
            }
        }
        return count;
    }
}
