package com.pos.puntoventaocr.test;

import com.pos.puntoventaocr.utils.PasswordUtils;

public class GenerarHashPassword {
    public static void main(String[] args) {
        String password = "admin123";
        String hash = PasswordUtils.hashPassword(password);

        System.out.println("=== GENERADOR DE HASH PARA CONTRASEÑAS ===");
        System.out.println();
        System.out.println("Contraseña original: " + password);
        System.out.println("Hash generado: " + hash);
        System.out.println();
        System.out.println("SQL para insertar usuario administrador:");
        System.out.println("INSERT INTO usuarios (nombre_usuario, password, nombre, apellidos, email, id_rol)");
        System.out.println("VALUES ('admin', '" + hash + "', 'Administrador', 'Sistema', 'admin@pos.com', 1);");
        System.out.println();

        boolean verifica = PasswordUtils.verificarPassword(password, hash);
        System.out.println("Verificación del hash: " + (verifica ? "✓ CORRECTO" : "✗ ERROR"));

        String hashSchema = "$2a$10$FhpbiaZmaO0PEZ5DgVa/EeHYI21b24L3ybnAE/7KamtFkSpbO5Eyu";
        boolean verificaSchema = PasswordUtils.verificarPassword(password, hashSchema);
        System.out.println("Hash de punto_venta.sql: " + (verificaSchema ? "✓ CORRECTO" : "✗ ERROR"));
    }
}
