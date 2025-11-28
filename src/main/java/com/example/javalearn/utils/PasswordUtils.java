package com.example.javalearn.utils;

import org.mindrot.jbcrypt.BCrypt; /// import this library to hash password

public class PasswordUtils {

    // hash the password using bcrypt
    public static String  hashPassword(String plainPassword){
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12)); /// generates a random salt with a cost of 12
    }

    // verify the password against the stored hash
    public static boolean checkPassword(String plainPassword, String hashedPassword){ ///  the plainPassword from the user input, String hashedPassword retrieve the existing password from the database
        return BCrypt.checkpw(plainPassword, hashedPassword); /// compares them securely
    }
}
