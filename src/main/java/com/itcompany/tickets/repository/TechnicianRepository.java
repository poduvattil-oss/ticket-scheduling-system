package com.itcompany.tickets.repository;

import com.itcompany.tickets.model.Technician;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class TechnicianRepository {
    private final Map<String, Technician> technicians = new ConcurrentHashMap<>();

    public Technician save(Technician technician) {
        technicians.put(technician.getId(), technician);
        return technician;
    }

    public Optional<Technician> findById(String id) {
        return Optional.ofNullable(technicians.get(id));
    }

    public List<Technician> findAll() {
        return new ArrayList<>(technicians.values());
    }
}
