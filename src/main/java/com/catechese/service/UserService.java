package com.catechese.service;

import com.catechese.dto.UserRegistrationDto;
import com.catechese.model.User;
import java.util.List;

public interface UserService {
    User registerNewUser(UserRegistrationDto registrationDto);
    boolean verifyUser(String token);
    User findByEmail(String email);
    User save(User user);
    User findById(Long id);
    List<User> findAllCatechistes();
    List<User> findAllAdmins();
    void deleteById(Long id);
    String encodePassword(String rawPassword); // Nouvelle méthode
}