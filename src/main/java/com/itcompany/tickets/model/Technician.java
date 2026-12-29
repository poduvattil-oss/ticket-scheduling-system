package com.itcompany.tickets.model;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Technician {
    private final String id;
    private final String name;
    private final Set<String> skills;
    private final int maxConcurrentTickets;
    private int assignedTickets;

    public Technician(String id, String name, Set<String> skills, int maxConcurrentTickets) {
        this.id = id;
        this.name = name;
        this.skills = new HashSet<>(skills);
        this.maxConcurrentTickets = maxConcurrentTickets;
        this.assignedTickets = 0;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<String> getSkills() {
        return skills;
    }

    public int getMaxConcurrentTickets() {
        return maxConcurrentTickets;
    }

    public synchronized int getAssignedTickets() {
        return assignedTickets;
    }

    public synchronized boolean isAvailable() {
        return assignedTickets < maxConcurrentTickets;
    }

    public boolean canHandle(String category) {
        return skills.stream().anyMatch(skill -> skill.equalsIgnoreCase(category));
    }

    public synchronized void assignTicket() {
        if (!isAvailable()) {
            throw new IllegalStateException("Technician " + name + " has no available capacity.");
        }
        assignedTickets++;
    }

    public synchronized void releaseTicket() {
        if (assignedTickets > 0) {
            assignedTickets--;
        }
    }

    @Override
    public String toString() {
        return "Technician{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", skills=" + skills +
                ", assignedTickets=" + assignedTickets +
                "/" + maxConcurrentTickets +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Technician)) return false;
        Technician that = (Technician) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
