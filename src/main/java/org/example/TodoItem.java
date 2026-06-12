package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TodoItem {

    public enum Status { PENDING, IN_PROGRESS, DONE }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final int id;
    private final String title;
    private volatile Status status;
    private final LocalDateTime createdAt;
    private volatile LocalDateTime updatedAt;

    public TodoItem(int id, String title) {
        this.id        = id;
        this.title     = title;
        this.status    = Status.PENDING;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public void setStatus(Status status) {
        this.status    = status;
        this.updatedAt = LocalDateTime.now();
    }

    public int       getId()        { return id; }
    public String    getTitle()     { return title; }
    public Status    getStatus()    { return status; }
    public String    getCreatedAt() { return createdAt.format(FMT); }
    public String    getUpdatedAt() { return updatedAt.format(FMT); }
}
