package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.User;
import fr.smartcampus.infrastructure.persistence.repository.UserRepository;
import fr.smartcampus.shared.dto.response.UserResponse;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public User getCurrentUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getEnseignant() != null ? user.getEnseignant().getPrenom() : null)
                .lastName(user.getEnseignant() != null ? user.getEnseignant().getNom() : null)
                .role(user.getRole())
                .enabled(Boolean.TRUE.equals(user.getEnabled()))
                .build();
    }
}
