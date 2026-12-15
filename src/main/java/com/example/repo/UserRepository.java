package com.example.repo;

import com.example.entity.User;
import com.example.entity.type.AuthProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.Optional;
@Repository
public interface UserRepository extends JpaRepository<User,Long>
{
   // public Optional<User> findById(Long id);

    public Optional<User> findByUsername(String username);

//  Optional<User> findByProviderAndProviderId(AuthProvider provider,String providerId);

    Optional<User> findByProviderAndProviderId(AuthProvider provider, String id);

   Optional<User> findByEmail(String email);

    //void deleteByUsername(String username);

    public void deleteById(Long id);
}
