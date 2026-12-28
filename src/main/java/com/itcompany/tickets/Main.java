package com.itcompany.tickets;

import com.itcompany.tickets.model.Priority;
import com.itcompany.tickets.repository.TechnicianRepository;
import com.itcompany.tickets.repository.TicketRepository;
import com.itcompany.tickets.service.TicketSchedulingService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Bean
    TicketSchedulingService ticketSchedulingService() {
        TicketSchedulingService service = new TicketSchedulingService(
                new TicketRepository(),
                new TechnicianRepository()
        );
        seedData(service);
        return service;
    }

    private void seedData(TicketSchedulingService service) {
        service.addTechnician("Alice Johnson", List.of("Network", "Security"), 2);
        service.addTechnician("Bob Smith", List.of("Hardware", "Software"), 2);
        service.addTechnician("Carol Lee", List.of("Software", "Network"), 1);

        service.createTicket(
                "VPN not connecting",
                "Remote employee cannot connect to VPN.",
                "Network",
                "David",
                Priority.HIGH,
                LocalDateTime.now().plusHours(1)
        );
        service.createTicket(
                "Laptop screen flickering",
                "Screen flickers intermittently.",
                "Hardware",
                "Emma",
                Priority.MEDIUM,
                LocalDateTime.now().plusHours(3)
        );
        service.createTicket(
                "Email phishing alert",
                "Suspicious email reported by finance team.",
                "Security",
                "Finance",
                Priority.CRITICAL,
                LocalDateTime.now().plusMinutes(30)
        );
    }
}
