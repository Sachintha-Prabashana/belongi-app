package com.belongi.api.modules.user.repository;

import com.belongi.api.modules.user.entity.User;
import com.belongi.api.modules.user.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    boolean existsByRole(UserRole role);
    Optional<User> findByEmail(String email);
}
