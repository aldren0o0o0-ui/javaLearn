package com.example.javalearn.utils;

import com.mysql.cj.conf.ConnectionUrl;

public class PasswordStrengthChecker {
    public static String checkStrength(String password){
        if (password.length() < 8){
            return "Weak: Password must be at least 8 characters long";
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()){
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecial = true;
        }
        if(!hasUpper || !hasLower || !hasDigit || !hasSpecial){
            return "Medium: User upper, lower, digit and special characters. ";
        }
        return "Strong";
    }
}
