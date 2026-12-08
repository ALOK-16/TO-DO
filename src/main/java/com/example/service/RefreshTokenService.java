package com.example.service;

import com.example.entity.RefreshToken;
import com.example.entity.User;
import com.example.exception.TokenException;
import com.example.repo.RefreshTokenRepository;
import com.example.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService
{
    @Value("${jwt.refresh-token-expiry}")
    private long refreshTokenExpiry;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    @Autowired
    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,UserRepository userRepository)
    {
        this.refreshTokenRepository=refreshTokenRepository;
        this.userRepository=userRepository;
    }

    public RefreshToken createRefreshToken(String username)
    {
        User user=userRepository.findByUsername(username).orElseThrow(()->new UsernameNotFoundException("User not found!"));
        return generateRefreshToken(user,UUID.randomUUID().toString());

    }
  private RefreshToken generateRefreshToken(User user,String family)
  {

       return refreshTokenRepository.save(
               RefreshToken.builder()
                       .user(user)
                       .refreshToken(UUID.randomUUID().toString())
                       .family(family)
                       .used(false)
                       .expiryDate(Instant.now().plusMillis(refreshTokenExpiry))
                       .build()
       );
  }


  @Transactional(noRollbackFor = TokenException.class)
   public RefreshToken rotateRefreshToken(String oldTokenValue)
   {
          RefreshToken oldToken=refreshTokenRepository.findByRefreshToken(oldTokenValue).orElseThrow(()-> new TokenException("Token not found"));

          if (oldToken.isUsed())
          {
              refreshTokenRepository.deleteAllByFamily(oldToken.getFamily());
              throw new TokenException("Refresh token reuse detected! All sessions invalidated.");
          }

          if (oldToken.isExpired())
          {
              refreshTokenRepository.delete(oldToken);
              throw new TokenException("Refresh token expired. Please log in again.");
          }

          oldToken.setUsed(true);
          refreshTokenRepository.save(oldToken);

       return generateRefreshToken(oldToken.getUser(), oldToken.getFamily());
   }


    @Transactional
    public void invalidateAllUserTokens(User user) {
        refreshTokenRepository.deleteAllByUser(user);
    }



    public RefreshToken getByToken(String token) {
        return refreshTokenRepository.findByRefreshToken(token)
                .orElseThrow(() -> new TokenException("Token not found"));
    }


    @Transactional
    public void deleteByToken(String tokenValue) {
        refreshTokenRepository.deleteByRefreshToken(tokenValue);
    }

}
