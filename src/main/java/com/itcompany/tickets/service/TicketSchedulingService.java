package com.itcompany.tickets.service;

import com.itcompany.tickets.model.Priority;
import com.itcompany.tickets.model.Status;
import com.itcompany.tickets.model.Technician;
import com.itcompany.tickets.model.Ticket;
import com.itcompany.tickets.repository.TechnicianRepository;
import com.itcompany.tickets.repository.TicketRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class TicketSchedulingService {
    private final TicketRepository ticketRepository;
    private final TechnicianRepository technicianRepository;

    public TicketSchedulingService(TicketRepository ticketRepository, TechnicianRepository technicianRepository) {
        this.ticketRepository = ticketRepository;
        this.technicianRepository = technicianRepository;
    }

    public synchronized Technician addTechnician(String name, List<String> skills, int maxConcurrentTickets) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Technician name is required.");
        }
        if (name.trim().length() > 100) {
            throw new IllegalArgumentException("Technician name must be at most 100 characters.");
        }
        if (maxConcurrentTickets <= 0) {
            throw new IllegalArgumentException("maxConcurrentTickets must be greater than 0.");
        }
        if (skills != null) {
            for (String skill : skills) {
                if (skill == null || skill.isBlank()) {
                    throw new IllegalArgumentException("Skills must not contain blank entries.");
                }
                if (skill.length() > 100) {
                    throw new IllegalArgumentException("Each skill must be at most 100 characters.");
                }
            }
        }
        Technician technician = new Technician(generateId("TECH"), name.trim(), new java.util.HashSet<>(skills), maxConcurrentTickets);
        return technicianRepository.save(technician);
    }

    public synchronized Ticket createTicket(String title,
                               String description,
                               String category,
                               String requester,
                               Priority priority,
                               LocalDateTime requestedAt) {
        validateRequired(title, "Title");
        validateRequired(category, "Category");
        validateRequired(requester, "Requester");
        validateLength(title, "Title", 120);
        validateLength(description, "Description", 2000);
        validateLength(category, "Category", 100);
        validateLength(requester, "Requester", 100);
        if (priority == null) {
            throw new IllegalArgumentException("Priority is required.");
        }
        LocalDateTime requested = requestedAt != null ? requestedAt : LocalDateTime.now().plusHours(1);
        Ticket ticket = new Ticket(
                generateId("TKT"),
                title.trim(),
                description == null ? "" : description.trim(),
                category.trim(),
                requester.trim(),
                priority,
                requested
        );
        return ticketRepository.save(ticket);
    }

    public synchronized Ticket scheduleTicket(String ticketId) {
        Ticket ticket = getTicketOrThrow(ticketId);
        if (ticket.getStatus() != Status.OPEN) {
            throw new IllegalStateException("Only OPEN tickets can be scheduled.");
        }

        Technician technician = findBestTechnician(ticket.getCategory())
                .orElseThrow(() -> new IllegalStateException("No available technician found for category: " + ticket.getCategory()));

        technician.assignTicket();
        ticket.schedule(technician.getId(), ticket.getRequestedAt());
        return ticket;
    }

    public synchronized Ticket startTicket(String ticketId) {
        Ticket ticket = getTicketOrThrow(ticketId);
        ticket.markInProgress();
        return ticket;
    }

    public synchronized Ticket resolveTicket(String ticketId) {
        Ticket ticket = getTicketOrThrow(ticketId);
        ticket.resolve();
        releaseTechnician(ticket.getAssignedTechnicianId());
        return ticket;
    }

    public synchronized Ticket closeTicket(String ticketId) {
        Ticket ticket = getTicketOrThrow(ticketId);
        ticket.close();
        return ticket;
    }

    public List<Ticket> listTickets() {
        return ticketRepository.findAll().stream()
                .sorted(Comparator
                        .comparing((Ticket t) -> t.getStatus() != Status.OPEN) // OPEN first
                        .thenComparing((Ticket t) -> -t.getPriority().getLevel())
                        .thenComparing(Ticket::getRequestedAt))
                .collect(Collectors.toList());
    }

    public List<Technician> listTechnicians() {
        return technicianRepository.findAll();
    }

    public Optional<Technician> findTechnician(String technicianId) {
        return technicianRepository.findById(technicianId);
    }

    private Optional<Technician> findBestTechnician(String category) {
        return technicianRepository.findAll().stream()
                .filter(Technician::isAvailable)
                .filter(tech -> tech.canHandle(category))
                .sorted(Comparator
                        .comparingInt(Technician::getAssignedTickets)
                        .thenComparingInt(Technician::getMaxConcurrentTickets).reversed())
                .findFirst();
    }

    private void releaseTechnician(String technicianId) {
        if (technicianId == null) return;
        technicianRepository.findById(technicianId).ifPresent(Technician::releaseTicket);
    }

    private Ticket getTicketOrThrow(String ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found: " + ticketId));
    }

    private void validateRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    private void validateLength(String value, String fieldName, int maxLength) {
        if (value != null && value.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " must be at most " + maxLength + " characters.");
        }
    }

    private String generateId(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
