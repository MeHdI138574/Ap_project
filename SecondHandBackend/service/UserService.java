package com.ap.SecondHandBackend.service;

import com.ap.SecondHandBackend.entity.User;
import com.ap.SecondHandBackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;


    public List<User> getAllUsers() {
        return userRepository.findAll();
    }


    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }


    public User createUser(User user) {
        return userRepository.save(user);
    }


    public User updateUser(Long id, User updatedUser) {

        User user = getUserById(id);

        user.setUsername(updatedUser.getUsername());
        user.setEmail(updatedUser.getEmail());
        user.setPassword(updatedUser.getPassword());
        user.setPhoneNumber(updatedUser.getPhoneNumber());

        return userRepository.save(user);
    }


    public void deleteUser(Long id) {

        User user = getUserById(id);

        userRepository.delete(user);
    }
}