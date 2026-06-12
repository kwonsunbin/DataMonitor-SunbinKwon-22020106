package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

public class DataMonitor {

    // ANSI codes
    private static final String RESET  = "[0m";
    private static final String BOLD   = "[1m";
    private static final String CYAN   = "[36m";
    private static final String GREEN  = "[32m";
    private static final String YELLOW = "[33m";
    private static final String BLUE   = "[34m";
    private static final String RED    = "[31m";
    private static final String GRAY   = "[90m";
    private static final String CLEAR  = "[2J[H";

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int REFRESH_MS = 1000;

    private final TodoRepository repo;
    private volatile boolean running = true;

    public DataMonitor(TodoRepository repo) {
        this.repo = repo;
    }

    public void start() {
        Thread thread = new Thread(() -> {
            while (running) {
                render();
                try { Thread.sleep(REFRESH_MS); } catch (InterruptedException e) { break; }
            }
        }, "monitor-thread");
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        running = false;
    }

    private void render() {
        StringBuilder sb = new StringBuilder();
        sb.append(CLEAR);

        long pending    = repo.countByStatus(TodoItem.Status.PENDING);
        long inProgress = repo.countByStatus(TodoItem.Status.IN_PROGRESS);
        long done       = repo.countByStatus(TodoItem.Status.DONE);
        int  total      = repo.size();

        // Header
        sb.append(BOLD).append(CYAN)
          .append("╔══════════════════════════════════════════════════════════╗\n")
          .append("║          DataMonitor — Todo List Console  v1.0           ║\n")
          .append("╚══════════════════════════════════════════════════════════╝")
          .append(RESET).append("\n");

        sb.append(GRAY).append("  Refreshed at: ")
          .append(LocalDateTime.now().format(TIME_FMT))
          .append(RESET).append("\n\n");

        // Stats bar
        sb.append(BOLD).append("  [ Stats ] ").append(RESET)
          .append(GRAY).append("Total: ").append(RESET).append(BOLD).append(total).append(RESET).append("  │  ")
          .append(YELLOW).append("⏳ Pending: ").append(pending).append(RESET).append("  │  ")
          .append(BLUE).append("🔄 In Progress: ").append(inProgress).append(RESET).append("  │  ")
          .append(GREEN).append("✅ Done: ").append(done).append(RESET)
          .append("\n\n");

        // Progress bar
        if (total > 0) {
            int barWidth = 40;
            int filled   = (int) ((done * barWidth) / total);
            sb.append("  [");
            sb.append(GREEN);
            sb.append("█".repeat(filled));
            sb.append(RESET);
            sb.append("░".repeat(barWidth - filled));
            sb.append("] ").append(BOLD).append(String.format("%.0f%%", (done * 100.0) / total)).append(RESET);
            sb.append("\n\n");
        }

        // Table header
        sb.append(BOLD)
          .append(String.format("  %-4s  %-28s  %-14s  %-8s  %-8s%n",
              "ID", "Title", "Status", "Created", "Updated"))
          .append(RESET);
        sb.append(GRAY)
          .append("  ").append("─".repeat(72))
          .append(RESET).append("\n");

        // Rows
        List<TodoItem> items = repo.findAll().stream()
            .sorted(Comparator.comparingInt(TodoItem::getId))
            .toList();

        for (TodoItem item : items) {
            String statusColor;
            String statusLabel;
            switch (item.getStatus()) {
                case PENDING     -> { statusColor = YELLOW; statusLabel = "⏳ PENDING    "; }
                case IN_PROGRESS -> { statusColor = BLUE;   statusLabel = "🔄 IN PROGRESS"; }
                default          -> { statusColor = GREEN;  statusLabel = "✅ DONE       "; }
            }

            String title = item.getTitle().length() > 26
                ? item.getTitle().substring(0, 23) + "..."
                : item.getTitle();

            sb.append(String.format("  %s%-4d%s  %-28s  %s%-14s%s  %-8s  %-8s%n",
                GRAY, item.getId(), RESET,
                title,
                statusColor, statusLabel, RESET,
                item.getCreatedAt(),
                item.getUpdatedAt()
            ));
        }

        if (items.isEmpty()) {
            sb.append(GRAY).append("  (no items)").append(RESET).append("\n");
        }

        sb.append(GRAY).append("\n  ").append("─".repeat(72)).append(RESET);
        sb.append("\n  ").append(GRAY).append("Press Ctrl+C to exit").append(RESET).append("\n");

        System.out.print(sb);
    }
}
