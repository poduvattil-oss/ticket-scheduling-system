# Ticket Scheduling System

A small web application for creating and scheduling IT support tickets. It includes a dashboard for ticket status, technician capacity, and ticket lifecycle actions.

## Run with Docker

From `D:\Java\ticket-scheduling-system`, start the application:

```powershell
docker compose up --build
```

Open [http://localhost:8080](http://localhost:8080) in your browser. Stop the app with `Ctrl+C`.

To run it in the background, use `docker compose up --build -d`; stop it with `docker compose down`.

## Run locally

Requires Java 17+ and Maven 3.8+:

```powershell
mvn spring-boot:run
```

Then visit [http://localhost:8080](http://localhost:8080).

## Features

- View ticket totals, priorities, status, requested times, and assigned technicians
- Create tickets and add technicians with skills and capacity
- Schedule open tickets to the best available technician
- Advance tickets through `OPEN -> SCHEDULED -> IN_PROGRESS -> RESOLVED -> CLOSED`
- Start, resolve, and close tickets from the dashboard

The application starts with sample tickets and technicians. Data is held in memory and resets when the application restarts.
