package com.catechese.service;

import com.catechese.dto.UserRegistrationDto;
import com.catechese.model.Role;
import com.catechese.model.User;
import com.catechese.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private ClasseService classeService;

    @Override
public User registerNewUser(UserRegistrationDto registrationDto) {
    // Vérifier si l'email existe déjà
    Optional<User> existingUser = userRepository.findByEmail(registrationDto.getEmail());
    if (existingUser.isPresent()) {
        throw new RuntimeException("Email déjà utilisé");
    }

    User user = new User();
    user.setFullName(registrationDto.getFullName());
    user.setEmail(registrationDto.getEmail());
    user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
    user.setEnabled(true);
    user.setTelephone(registrationDto.getTelephone());
    user.setSpecialite(registrationDto.getSpecialite());
    
    // Définir le rôle (par défaut CATECHISTE si null)
    if (registrationDto.getRole() != null) {
        user.setRole(registrationDto.getRole());
    } else {
        user.setRole(Role.CATECHISTE);
    }
    
    // Attribuer une classe si c'est un catéchiste et si classeId est présent
    if (registrationDto.getClasseId() != null && registrationDto.getClasseId() > 0) {
        user.setClasseAttribuee(classeService.findById(registrationDto.getClasseId()).orElse(null));
    }

    return userRepository.save(user);
}

    @Override
    public boolean verifyUser(String token) {
        Optional<User> userOpt = userRepository.findByVerificationToken(token);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getTokenCreationDate().plusHours(24).isAfter(LocalDateTime.now())) {
                user.setEnabled(true);
                user.setVerificationToken(null);
                userRepository.save(user);
                return true;
            }
        }
        return false;
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }
    
    @Override
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
    
    @Override
    public List<User> findAllCatechistes() {
        return userRepository.findByRole(Role.CATECHISTE);
    }
    
    @Override
    public List<User> findAllAdmins() {
        return userRepository.findByRole(Role.ADMIN);
    }
    
    @Override
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }
    
    @Override
    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
}
