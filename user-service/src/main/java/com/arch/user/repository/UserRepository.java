package com.arch.user.repository;

import com.arch.user.model.User;

public interface UserRepository {
    User save(User u);
    User findById(long id);
}
