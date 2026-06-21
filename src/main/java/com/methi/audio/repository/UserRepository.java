package com.methi.audio.repository;

import com.methi.audio.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.BitSet;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmailOrUsername(String email, String usename);

    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
}
