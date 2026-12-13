package com.bachelorprojekt_backend.repository;
import com.bachelorprojekt_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByUsername(String username);
    List<User> findAllByTenant_Id(UUID tenantId);
}
