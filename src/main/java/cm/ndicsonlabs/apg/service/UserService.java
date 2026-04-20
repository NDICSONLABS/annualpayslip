package cm.ndicsonlabs.apg.service;

import cm.ndicsonlabs.apg.dto.UserDTO;
import cm.ndicsonlabs.apg.entity.Role;
import cm.ndicsonlabs.apg.entity.User;
import cm.ndicsonlabs.apg.repository.UserRepository;
import cm.ndicsonlabs.apg.security.PasswordEncoderConfig;
import jakarta.annotation.PostConstruct;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository repository;
    private final PasswordEncoderConfig passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoderConfig passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void initAdmin() {
        repository.findByUsername("admin").orElseGet(() -> {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.passwordEncoder().encode("password"));
            admin.setDepartment("700");
            admin.addRole(Role.ADMIN);
            admin.setEnabled(true);
            return repository.save(admin);
        });
    }

    public Optional<User> findByUsername(String username) {
        return repository.findByUsername(username);
    }

    // ==================== NEW METHODS FOR CRUD ====================
    public List<User> findAllUsers() {
        return repository.findAll();
    }

    public Optional<User> findById(Long id) {
        return repository.findById(id);
    }

    public User save(User user) {
        return repository.save(user);
    }

    public void delete(User user) {
        repository.delete(user);
    }

    // ==================== DTO MAPPING (secure & clean) ====================
    public UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setPassword(null);                     // never expose hashed password
        dto.setEnabled(user.isEnabled());
        dto.setDepartment(user.getDepartment());
        dto.setRoles(new HashSet<>(user.getRoles()));
        return dto;
    }

    /**
     * Converts DTO → User entity.
     * If password is blank on UPDATE → keep existing password.
     * If password is provided on CREATE or UPDATE → encode it.
     */
    public User fromDTO(UserDTO dto, User existingUser) {
        User user = (existingUser != null) ? existingUser : new User();

        if (dto.getId() != null) {
            user.setId(dto.getId());
        }
        user.setUsername(dto.getUsername());

        // Only encode & set password if the user actually typed something new
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.passwordEncoder().encode(dto.getPassword()));
        }
        // else: on UPDATE → keep the old hashed password

        user.setEnabled(dto.isEnabled());
        user.setDepartment(dto.getDepartment());
        user.setRoles(dto.getRoles());

        return user;
    }

    @Override
    public User loadUserByUsername(String username) throws UsernameNotFoundException {
        return repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
