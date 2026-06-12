package org.example;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class TodoRepository {

    private final ConcurrentHashMap<Integer, TodoItem> store = new ConcurrentHashMap<>();
    private final AtomicInteger idSeq = new AtomicInteger(1);

    public TodoItem add(String title) {
        int id   = idSeq.getAndIncrement();
        TodoItem item = new TodoItem(id, title);
        store.put(id, item);
        return item;
    }

    public boolean updateStatus(int id, TodoItem.Status status) {
        TodoItem item = store.get(id);
        if (item == null) return false;
        item.setStatus(status);
        return true;
    }

    public boolean delete(int id) {
        return store.remove(id) != null;
    }

    public Collection<TodoItem> findAll() {
        return store.values();
    }

    public long countByStatus(TodoItem.Status status) {
        return store.values().stream().filter(i -> i.getStatus() == status).count();
    }

    public int size() {
        return store.size();
    }
}
