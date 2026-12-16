package com.lerneon.backend.features.auth.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lerneon.backend.features.auth.models.entities.RefreshToken;
import com.lerneon.backend.features.user.models.entities.User;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Integer> {
    Optional<RefreshToken> findByToken(String token);

    void deleteAllByUser(User user);
}
