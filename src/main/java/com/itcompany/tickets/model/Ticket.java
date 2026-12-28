package com.itcompany.tickets.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Ticket {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String id;
    private final String title;
    private final String description;
    private final String category;
    private final String requester;
    private final Priority priority;
    private final LocalDateTime createdAt;
    private final LocalDateTime requestedAt;
    private LocalDateTime scheduledAt;
    private Status status;
    private String assignedTechnicianId;

    public Ticket(String id,
                  String title,
                  String description,
                  String category,
                  String requester,
                  Priority priority,
                  LocalDateTime requestedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.requester = requester;
        this.priority = priority;
        this.createdAt = LocalDateTime.now();
        this.requestedAt = requestedAt;
        this.status = Status.OPEN;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getRequester() {
        return requester;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public Status getStatus() {
        return status;
    }

    public String getAssignedTechnicianId() {
        return assignedTechnicianId;
    }

    public void schedule(String technicianId, LocalDateTime scheduledAt) {
        this.assignedTechnicianId = technicianId;
        this.scheduledAt = scheduledAt;
        this.status = Status.SCHEDULED;
    }

    public void markInProgress() {
        if (status != Status.SCHEDULED) {
            throw new IllegalStateException("Ticket must be scheduled before starting work.");
        }
        this.status = Status.IN_PROGRESS;
    }

    public void resolve() {
        if (status != Status.IN_PROGRESS && status != Status.SCHEDULED) {
            throw new IllegalStateException("Ticket must be scheduled or in progress before resolving.");
        }
        this.status = Status.RESOLVED;
    }

    public void close() {
        if (status != Status.RESOLVED) {
            throw new IllegalStateException("Ticket must be resolved before closing.");
        }
        this.status = Status.CLOSED;
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", requester='" + requester + '\'' +
                ", priority=" + priority +
                ", status=" + status +
                ", requestedAt=" + format(requestedAt) +
                ", scheduledAt=" + format(scheduledAt) +
                ", technician='" + (assignedTechnicianId == null ? "unassigned" : assignedTechnicianId) + '\'' +
                '}';
    }

    private String format(LocalDateTime time) {
        return time == null ? "-" : time.format(FORMATTER);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ticket)) return false;
        Ticket ticket = (Ticket) o;
        return Objects.equals(id, ticket.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
