package com.example.repo;

import com.example.entity.RefreshToken;
import com.example.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long>
{
    Optional<RefreshToken> findByRefreshToken(String token);

    void deleteByUser(User user);

    void deleteAllByFamily(String Family);

    void deleteAllByUser(User user);

    void deleteByRefreshToken(String tokenValue);
}
