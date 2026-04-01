package com.lyvo.model;

import java.io.Serializable;

/**
 * Represents a user in the Lyvo Bus Ticketing System.
 * Maps to the users table in the database.
 */
public class Users implements Serializable {
    
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private Role role;
    private UserCategory userCategory;
    
    /**
     * User roles in the system
     */
    public enum Role {
        PASSENGER("passenger"),
        ADMIN("admin");
        
        private final String value;
        
        Role(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static Role fromString(String text) {
            for (Role role : Role.values()) {
                if (role.value.equalsIgnoreCase(text)) {
                    return role;
                }
            }
            throw new IllegalArgumentException("No role with value " + text + " found");
        }
    }
    
    /**
     * User categories for discount purposes
     */
    public enum UserCategory {
        REGULAR("regular"),
        STUDENT("student"),
        SENIOR("senior");
        
        private final String value;
        
        UserCategory(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static UserCategory fromString(String text) {
            for (UserCategory category : UserCategory.values()) {
                if (category.value.equalsIgnoreCase(text)) {
                    return category;
                }
            }
            return REGULAR; // Default to regular if not found
        }
    }
    
    // Default constructor
    public Users() {
        this.userCategory = UserCategory.REGULAR; // Default value
    }
    
    // Parameterized constructor
    public Users(String username, String password, String fullName, String email, Role role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.userCategory = UserCategory.REGULAR; // Default value
    }
    
    // Full constructor
    public Users(int id, String username, String password, String fullName, String email, Role role, UserCategory userCategory) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.userCategory = userCategory;
    }
    
    // Getters and Setters
    
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public UserCategory getUserCategory() {
        return userCategory;
    }

    public void setUserCategory(UserCategory userCategory) {
        this.userCategory = userCategory;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", userCategory=" + userCategory +
                '}';
    }
}
