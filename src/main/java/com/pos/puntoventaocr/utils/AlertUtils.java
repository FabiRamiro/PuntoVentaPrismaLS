package com.pos.puntoventaocr.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import java.util.Optional;

public class AlertUtils {

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().clear();

        alert.showAndWait();
    }

    public static void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().clear();

        alert.showAndWait();
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().clear();

        alert.showAndWait();
    }

    public static Optional<ButtonType> showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().clear();

        return alert.showAndWait();
    }

    public static boolean showConfirmationDialog(String title, String message) {
        Optional<ButtonType> result = showConfirmation(title, message);
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    public static void showSuccess(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().clear();

        alert.showAndWait();
    }

    public static Optional<String> showTextDialog(String title, String message, String defaultText) {
        TextInputDialog dialog = new TextInputDialog(defaultText);
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(message);

        Stage stage = (Stage) dialog.getDialogPane().getScene().getWindow();
        stage.getIcons().clear();

        return dialog.showAndWait();
    }

    public static void mostrarInformacion(String title, String message) {
        showInfo(title, message);
    }

    public static void mostrarError(String title, String message) {
        showError(title, message);
    }

    public static Optional<String> mostrarDialogoTexto(String title, String message, String defaultText) {
        return showTextDialog(title, message, defaultText);
    }

    public static boolean showConfirmationBoolean(String title, String message) {
        return showConfirmationDialog(title, message);
    }

    public static Optional<ButtonType> confirmDialog(String title, String message) {
        return showConfirmation(title, message);
    }

    public static Optional<String> showInputDialog(String title, String message, String defaultText) {
        return showTextDialog(title, message, defaultText);
    }
}
