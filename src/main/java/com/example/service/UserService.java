package com.example.service;



import com.example.dto.DeleteAccountDto;
import com.example.dto.RegisterRequestDto;
import com.example.dto.UpdateUserDto;
import com.example.dto.UserResponseDto;
import com.example.entity.Attachment;
import com.example.entity.User;
import com.example.entity.type.AuthProvider;
import com.example.file.FileStorageService;
import com.example.repo.UserRepository;
import com.example.securityconfig.AuthUtil;
import com.example.securityconfig.UserDetail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService
{
    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;


    private final AuthUtil authUtil;
    private final FileStorageService storage;

    public UserService(AuthUtil authUtil, FileStorageService storage) {
        this.authUtil = authUtil;
        this.storage = storage;
    }

    //CREATE-USER
    @Transactional
    public User register(RegisterRequestDto request)
    {
        String username = request.getUsername();
        String email = (request.getEmail() == null || request.getEmail().isBlank())
                ? null : request.getEmail().trim().toLowerCase();

        if (userRepository.findByUsername(username).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        if (email != null && userRepository.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setProvider(AuthProvider.LOCAL);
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

    public UserResponseDto updateUser(UpdateUserDto request) {

        String currentUsername = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User oldUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        boolean usernameChanged = false;

        if (request.getUsername() != null
                && !request.getUsername().equals(oldUser.getUsername())) {
            if (userRepository.findByUsername(request.getUsername()).isPresent()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Username already exists");
            }
            oldUser.setUsername(request.getUsername());
            usernameChanged = true;
        }

        if (request.getPassword() != null) {
            boolean hasPassword = oldUser.getPassword() != null
                    && !oldUser.getPassword().isBlank();

            if (hasPassword) {
                if (request.getCurrentPassword() == null
                        || request.getCurrentPassword().isBlank()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Current password is required to set a new password");
                }
                if (!passwordEncoder.matches(request.getCurrentPassword(),
                        oldUser.getPassword())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Current password is incorrect");
                }
            }
            oldUser.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getEmail() != null) oldUser.setEmail(request.getEmail());
        if (request.getAvatarUrl() != null) oldUser.setAvatarUrl(request.getAvatarUrl());

        User updatedUser = userRepository.save(oldUser);
        UserResponseDto response = mapToUserResponse(updatedUser);

        if (usernameChanged) {
            response.setAccessToken(
                    authUtil.generateAccessToken(new UserDetail(updatedUser)));
        }
        return response;
    }

    private UserResponseDto mapToUserResponse(User user) {

        return UserResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .avatarUrl(user.getAvatarUrl())
                .provider(user.getProvider() != null
                        ? user.getProvider().name()
                        : null)
                .build();
    }





//    //DELETE-USER-BY-ID
//    public void deleteUserBYId(Long id)
//    {
//        if (!userRepository.existsById(id)) {
//            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
//        }
//        userRepository.deleteById(id);
//
//    }


    @Transactional
    public void deleteUser(DeleteAccountDto body) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        boolean hasPassword = user.getPassword() != null && !user.getPassword().isBlank();

        if (hasPassword) {
            if (body == null || body.getPassword() == null || body.getPassword().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required to delete account");
            }
            if (!passwordEncoder.matches(body.getPassword(), user.getPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Incorrect password");
            }
        } else {
            if (body == null || !"DELETE".equals(body.getConfirmation())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type DELETE to confirm account deletion");
            }
        }

        // NEW: collect file names BEFORE deleting, because the rows disappear with the user
        List<String> files = user.getTasks().stream()
                .flatMap(t -> t.getAttachments().stream())
                .map(Attachment::getStoredName)
                .toList();

        userRepository.delete(user);

        // NEW: delete the files from disk only if the DB transaction commits
        AttachmentService.afterCommit(() -> files.forEach(storage::delete));
    }
}
