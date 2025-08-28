package taskTest.service;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import taskTest.domain.Role;
import taskTest.domain.User;
import taskTest.dto.UserRequest;
import taskTest.dto.UserResponse;
import taskTest.exception.UserNotFoundException;
import taskTest.repository.RoleRepository;
import taskTest.repository.UserRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Transactional
    public UserResponse createUser(UserRequest request) {
        // Проверяем, существует ли роль, если нет - создаем новую
        Role role = roleRepository.findByRoleName(request.getRoleName())
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setRoleName(request.getRoleName());
                    return roleRepository.save(newRole);
                });

        // Проверяем уникальность номера телефона
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new IllegalArgumentException("Phone number already exists");
        }

        User user = new User();
        user.setFio(request.getFio());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setAvatar(request.getAvatar());
        user.setRole(role);

        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    @Cacheable(value = "users", key = "#id")
    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        return mapToResponse(user);
    }

    @CachePut(value = "users", key = "#id")
    @Transactional
    public UserResponse updateUser(UUID id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        // Проверяем уникальность номера телефона, если он изменен
        if (!user.getPhoneNumber().equals(request.getPhoneNumber()) &&
                userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new IllegalArgumentException("Phone number already exists");
        }

        // Обновляем или создаем роль
        Role role = roleRepository.findByRoleName(request.getRoleName())
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setRoleName(request.getRoleName());
                    return roleRepository.save(newRole);
                });

        user.setFio(request.getFio());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setAvatar(request.getAvatar());
        user.setRole(role);

        User updatedUser = userRepository.save(user);
        return mapToResponse(updatedUser);
    }

    @CacheEvict(value = "users", key = "#id")
    @Transactional
    public void deleteUser(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        userRepository.delete(user);
    }

    private UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setFio(user.getFio());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setAvatar(user.getAvatar());
        response.setRoleName(user.getRole().getRoleName());
        return response;
    }
}
