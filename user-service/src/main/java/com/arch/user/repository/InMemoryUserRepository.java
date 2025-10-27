package com.arch.user.repository;

import com.arch.user.model.User;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryUserRepository implements UserRepository {
    private final ConcurrentHashMap<Long, User> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    @Override
    public User save(User u) {
        long id = seq.getAndIncrement();
        u.setId(id);
        store.put(id, u);
        return u;
    }

    @Override
    public User findById(long id) { return store.get(id); }
}
