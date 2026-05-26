package com.btvn.ss10ex2.repository;

import com.btvn.ss10ex2.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}


