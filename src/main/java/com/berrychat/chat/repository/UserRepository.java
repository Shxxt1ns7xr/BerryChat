package com.berrychat.chat.repository;

import com.berrychat.chat.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    java.util.List<User> findTop100ByUsernameContainingIgnoreCaseAndIdNotOrderByUsernameAsc(String q, Long id);
    java.util.List<User> findTop20ByUsernameContainingIgnoreCaseAndIdNot(String q, Long id);
}
