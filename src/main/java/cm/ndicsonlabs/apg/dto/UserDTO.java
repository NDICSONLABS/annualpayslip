package cm.ndicsonlabs.apg.dto;

import cm.ndicsonlabs.apg.entity.Role;

import java.util.HashSet;
import java.util.Set;

// =============================================
// 1. NEW FILE: UserDTO.java
// (Place in the same package as your User entity)
// =============================================
public class UserDTO {

    private Long id;
    private String username;
    private String password;           // plain-text only during create/update
    private boolean enabled = true;
    private String department;
    private Set<Role> roles = new HashSet<>();

    public UserDTO() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> roles) {
        this.roles = roles == null ? new HashSet<>() : new HashSet<>(roles);
    }
}