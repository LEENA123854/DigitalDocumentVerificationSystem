package com.digitalverification.service;

import com.digitalverification.dao.UserDAO;
import com.digitalverification.model.User;

import java.util.List;
import java.util.regex.Pattern;

public class UserService {

    private final UserDAO userDAO;
    private final PasswordService passwordService;

    // Regular expressions for input validation
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    private static final Pattern MOBILE_PATTERN =
            Pattern.compile("^[0-9]{10,15}$");

    // Default Constructor
    public UserService() {
        this.userDAO = new UserDAO();
        this.passwordService = new PasswordService();
    }

    // Constructor injection for testing flexibility
    public UserService(UserDAO userDAO, PasswordService passwordService) {
        this.userDAO = userDAO;
        this.passwordService = passwordService;
    }

    /**
     * Authenticates a user by email and plain-text candidate password.
     *
     * @param email User email address
     * @param rawPassword Plain-text password entered during login
     * @return Authenticated User object if successful, null if invalid credentials
     */
    public User authenticate(String email, String rawPassword) {
        if (email == null || email.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }

        User user = userDAO.getUserByEmail(email.trim().toLowerCase());
        if (user == null) {
            return null; // Email not found
        }

        // Verify plain-text password against stored BCrypt hash
        boolean passwordMatches = passwordService.checkPassword(rawPassword, user.getPassword());
        if (passwordMatches) {
            return user;
        }

        return null; // Invalid password
    }

    /**
     * Registers a new user account after validating input rules, executor privileges, and duplicate email prevention.
     *
     * @param user User model containing registration details
     * @param executorUserId ID of user performing registration (0 for public self-registration of HOLDER)
     * @return true if created successfully, false otherwise
     * @throws IllegalArgumentException if validation rules fail, executor lacks permissions, or email exists
     */
    public boolean registerUser(User user, int executorUserId) {
        if (user == null) {
            throw new IllegalArgumentException("User details cannot be null.");
        }

        // 1. Validate input data fields
        validateUserData(user.getName(), user.getEmail(), user.getMobileNo(), user.getRole());

        // 2. Validate password pattern
        if (!passwordService.isValidPasswordPattern(user.getPassword())) {
            throw new IllegalArgumentException("Password must be at least 8 characters long.");
        }

        // 3. RBAC Enforcement via executorUserId
        validateExecutorPermissions(executorUserId, user.getRole());

        // 4. Prevent duplicate email registration
        String cleanEmail = user.getEmail().trim().toLowerCase();
        User existingUser = userDAO.getUserByEmail(cleanEmail);
        if (existingUser != null) {
            throw new IllegalArgumentException("Email address '" + cleanEmail + "' is already registered.");
        }

        // 5. Hash password with BCrypt before storing
        String hashedPassword = passwordService.hashPassword(user.getPassword());

        // 6. Build clean user model for persistence
        User userToSave = new User();
        userToSave.setName(user.getName().trim());
        userToSave.setEmail(cleanEmail);
        userToSave.setMobileNo(user.getMobileNo().trim());
        userToSave.setPassword(hashedPassword);
        userToSave.setRole(user.getRole().toUpperCase());

        return userDAO.createUser(userToSave);
    }

    /**
     * Fetches a user by their primary key ID.
     */
    public User getUserById(int userId) {
        if (userId <= 0) {
            return null;
        }
        return userDAO.getUserById(userId);
    }

    /**
     * Fetches a user by email address.
     */
    public User getUserByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return userDAO.getUserByEmail(email.trim().toLowerCase());
    }

    /**
     * Retrieves all registered users in the system.
     */
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    /**
     * Updates profile information (Name, Mobile, Email, Role) for an existing user.
     *
     * @param user Updated User object
     * @param executorUserId ID of administrative user performing update
     * @return true if updated successfully
     * @throws IllegalArgumentException if user does not exist, executor lacks permissions, or validations fail
     */
    public boolean updateUserProfile(User user, int executorUserId) {
        if (user == null || user.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user ID for update.");
        }

        // 1. Validate executor exists and has ADMIN privileges
        User executor = userDAO.getUserById(executorUserId);
        if (executor == null || !executor.isAdmin()) {
            throw new IllegalArgumentException("Unauthorized: Only an ADMIN can update user profiles.");
        }

        // 2. Check if target user exists
        User existingUser = userDAO.getUserById(user.getUserId());
        if (existingUser == null) {
            throw new IllegalArgumentException("User with ID " + user.getUserId() + " does not exist.");
        }

        // 3. Validate user data
        validateUserData(user.getName(), user.getEmail(), user.getMobileNo(), user.getRole());

        // 4. Email change check - ensure new email is not taken by another user
        String cleanEmail = user.getEmail().trim().toLowerCase();
        if (!cleanEmail.equalsIgnoreCase(existingUser.getEmail())) {
            User emailCheck = userDAO.getUserByEmail(cleanEmail);
            if (emailCheck != null && emailCheck.getUserId() != user.getUserId()) {
                throw new IllegalArgumentException("Email address '" + cleanEmail + "' is already in use by another user.");
            }
        }

        // 5. Apply updates
        existingUser.setName(user.getName().trim());
        existingUser.setEmail(cleanEmail);
        existingUser.setMobileNo(user.getMobileNo().trim());
        existingUser.setRole(user.getRole().toUpperCase());

        return userDAO.updateUser(existingUser);
    }

    /**
     * Helper method to validate executor rights during user creation.
     */
    private void validateExecutorPermissions(int executorUserId, String targetRole) {
        // Public self-registration allowed ONLY for HOLDER role
        if (executorUserId == 0) {
            if (!"HOLDER".equalsIgnoreCase(targetRole)) {
                throw new IllegalArgumentException("Public self-registration is allowed only for the HOLDER role.");
            }
            return;
        }

        // If an executor is specified, verify that the executor exists and is an ADMIN
        User executor = userDAO.getUserById(executorUserId);
        if (executor == null || !executor.isAdmin()) {
            throw new IllegalArgumentException("Unauthorized: Only active ADMIN users can manage account creations.");
        }
    }

    /**
     * Helper method to validate name, email, mobile number, and role format.
     */
    private void validateUserData(String name, String email, String mobileNo, String role) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }

        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Invalid email format.");
        }

        if (mobileNo == null || !MOBILE_PATTERN.matcher(mobileNo.trim()).matches()) {
            throw new IllegalArgumentException("Mobile number must contain between 10 and 15 digits.");
        }

        if (role == null || (!role.equalsIgnoreCase("ADMIN")
                && !role.equalsIgnoreCase("ISSUER")
                && !role.equalsIgnoreCase("HOLDER"))) {
            throw new IllegalArgumentException("Invalid user role. Role must be ADMIN, ISSUER, or HOLDER.");
        }
    }
}