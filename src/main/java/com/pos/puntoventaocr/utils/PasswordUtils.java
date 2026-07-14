package com.pos.puntoventaocr.utils;

import org.mindrot.jbcrypt.BCrypt;
import java.security.SecureRandom;

public class PasswordUtils {

    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public static boolean verificarPassword(String password, String hashedPassword) {
        try {
            return password != null
                    && hashedPassword != null
                    && hashedPassword.startsWith("$2")
                    && BCrypt.checkpw(password, hashedPassword);
        } catch (Exception e) {
            System.err.println("Error al verificar contraseña: " + e.getMessage());
            return false;
        }
    }

    public static boolean validarFortaleza(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        boolean tieneLetra = false;
        boolean tieneNumero = false;

        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                tieneLetra = true;
            }
            if (Character.isDigit(c)) {
                tieneNumero = true;
            }
            if (tieneLetra && tieneNumero) {
                return true;
            }
        }

        return false;
    }

    public static String generarPasswordTemporal() {
        String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder password = new StringBuilder();
        SecureRandom random = new SecureRandom();

        for (int i = 0; i < 8; i++) {
            password.append(caracteres.charAt(random.nextInt(caracteres.length())));
        }

        return password.toString();
    }

    public static String validarPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return "La contraseña no puede estar vacía";
        }

        if (password.length() < 6) {
            return "La contraseña debe tener al menos 6 caracteres";
        }

        if (password.length() > 50) {
            return "La contraseña no puede tener más de 50 caracteres";
        }

        if (!validarFortaleza(password)) {
            return "La contraseña debe contener al menos una letra y un número";
        }

        return null;
    }

    public static int calcularFortaleza(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }

        int puntaje = 0;

        if (password.length() >= 6) puntaje++;
        if (password.matches(".*[a-z].*")) puntaje++;
        if (password.matches(".*[A-Z].*")) puntaje++;
        if (password.matches(".*[0-9].*")) puntaje++;

        return puntaje;
    }

    public static boolean verificarPasswordDebug(String password, String hashedPassword) {
        boolean resultado = verificarPassword(password, hashedPassword);
        System.out.println("Resultado de la verificación de contraseña: " + resultado);
        return resultado;
    }
}
