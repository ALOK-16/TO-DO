package com.example.service;



import com.example.dto.RegisterRequestDto;
import com.example.dto.UserResponseDto;
import com.example.entity.User;
import com.example.entity.type.AuthProvider;
import com.example.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
@Service
public class UserService
{
    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;


    //CREATE-USER
    public User createUser(User user)
    {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setProvider(AuthProvider.LOCAL);
        //registerRequestDto.setPassword(passwordEncoder.encode(registerRequestDto.getPassword()));
        return userRepository.save(user);
    }

    //GET-USER-BY-USERNAME
    public UserResponseDto getUserByUsername()
    {
        Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
        String username= authentication.getName();
        User user=userRepository.findByUsername(username).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found!!"));

        UserResponseDto dto=new UserResponseDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setProvider(String.valueOf(user.getProvider()));
        return dto;
    }


    //UPDATE-USER
    public User updateUser(User user)
    {
        Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
        String username= authentication.getName();
        User olduser=userRepository.findByUsername(username).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"user not found"));
        if (user.getPassword()!=null && !user.getPassword().isEmpty())
        {
            olduser.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return userRepository.save(olduser);

    }



    //DELETE-USER-BY-ID
    public void deleteUserBYId(Long id)
    {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        userRepository.deleteById(id);

    }

}
