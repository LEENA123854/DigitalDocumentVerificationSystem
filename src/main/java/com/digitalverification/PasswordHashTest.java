
package com.digitalverification;

import com.digitalverification.service.PasswordService;

public class PasswordHashTest {
    public static void main(String[] args) {
        PasswordService passwordService = new PasswordService();

        String hash = passwordService.hashPassword("Password@123");

        System.out.println("New BCrypt hash:");
        System.out.println(hash);

        System.out.println("Password check: "
                + passwordService.checkPassword("Password@123", hash));
    }
}
