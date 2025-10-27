package edu.uiuc.cs427app.auth;

// Helper for validating passwords
public class PasswordValidator {
    
    // Check if password meets requirements: 8+ chars, letter, digit, special char
    public static PasswordValidationResult validate(String password) {
        if (password == null || password.isEmpty()) {
            return new PasswordValidationResult(false, "Password is required");
        }
        
        if (password.length() < 8) {
            return new PasswordValidationResult(false, 
                "Password must be at least 8 characters long");
        }
        
        // Check if contains at least one letter
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        if (!hasLetter) {
            return new PasswordValidationResult(false, 
                "Password must contain at least one letter");
        }
        
        // Check if contains at least one digit
        boolean hasDigit = password.matches(".*\\d.*");
        if (!hasDigit) {
            return new PasswordValidationResult(false, 
                "Password must contain at least one digit");
        }
        
        // Check if contains at least one special character
        boolean hasSpecialChar = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\",./<>?].*");
        if (!hasSpecialChar) {
            return new PasswordValidationResult(false, 
                "Password must contain at least one special character");
        }
        
        return new PasswordValidationResult(true, "Valid password");
    }
    
    // Stores validation result
    public static class PasswordValidationResult {
        private final boolean isValid;
        private final String message;
        
        public PasswordValidationResult(boolean isValid, String message) {
            this.isValid = isValid;
            this.message = message;
        }
        
        public boolean isValid() {
            return isValid;
        }
        
        public String getMessage() {
            return message;
        }
    }
}

