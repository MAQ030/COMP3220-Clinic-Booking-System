// This code was developed with assistance from AI.
// Review, test, and understand the code before submission.

package clinic.ui;

import java.time.LocalDate;
import java.util.List;

import clinic.domain.Doctor;
import clinic.domain.Appointment;
import clinic.service.DoctorService;
import clinic.service.AppointmentService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.control.TextArea;

public class DoctorView {

    private DoctorService doctorService;
    private AppointmentService appointmentService;

    public DoctorView(DoctorService doctorService,
                      AppointmentService appointmentService) {

        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    public void show() {

        Stage stage = new Stage();

        // Page heading
        Label title = new Label("Doctor Schedule");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#174B63"));

        Label subtitle = new Label(
                "View your scheduled appointments and patient information.");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.DIMGRAY);
        subtitle.setWrapText(true);

        // Schedule input fields
        TextField doctorIdField = new TextField();
        doctorIdField.setPromptText("Enter doctor ID");

        TextField startDateField = new TextField();
        startDateField.setPromptText("YYYY-MM-DD");

        TextField endDateField = new TextField();
        endDateField.setPromptText("YYYY-MM-DD");

        for (TextField field : new TextField[] {
                doctorIdField, startDateField, endDateField}) {
            field.setPrefHeight(35);
            field.setFont(Font.font("Arial", 14));
        }

        Button scheduleButton = new Button("View Schedule");
        scheduleButton.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        scheduleButton.setPrefHeight(40);
        scheduleButton.setMaxWidth(Double.MAX_VALUE);

        TextArea scheduleDisplay = new TextArea(
                "Enter your doctor ID and date range to view appointments.");
        scheduleDisplay.setFont(Font.font("Arial", 14));
        scheduleDisplay.setWrapText(true);
        scheduleDisplay.setEditable(false);
        scheduleDisplay.setPrefRowCount(12);

        // Retrieve the doctor's schedule
        scheduleButton.setOnAction(event -> {

            try {
                int doctorId = Integer.parseInt(doctorIdField.getText());

                LocalDate startDate =
                        LocalDate.parse(startDateField.getText());

                LocalDate endDate =
                        LocalDate.parse(endDateField.getText());

                Doctor doctor = doctorService.getDoctor(doctorId);

                if (doctor == null) {
                    scheduleDisplay.setText("Doctor not found.");
                    return;
                }

                if (endDate.isBefore(startDate)) {
                    scheduleDisplay.setText("Enter a valid date range.");
                    return;
                }

                List<Appointment> appointments =
                        appointmentService.getDoctorAppointment(
                                doctorId, startDate, endDate);

                String result = "Doctor: " + doctor.getName() + "\n\n";

                boolean hasAppointments = false;

                for (Appointment appointment : appointments) {

                    if ("Cancelled".equals(appointment.getStatus())) {
                        continue;
                    }

                    hasAppointments = true;

                    result = result
                            + "Appointment ID: "
                            + appointment.getAppointmentId()
                            + "\nPatient ID: "
                            + appointment.getPatient().getPatientId()
                            + "\nPatient: "
                            + appointment.getPatient().getName()
                            + "\nPhone: "
                            + appointment.getPatient().getPhone()
                            + "\nDate: " + appointment.getDate()
                            + "\nTime: "
                            + appointment.getTimeSlot().getStartTime()
                            + " - "
                            + appointment.getTimeSlot().getEndTime()
                            + "\nStatus: " + appointment.getStatus()
                            + "\n\n";
                }

                if (!hasAppointments) {
                    result = result + "No scheduled appointments found.";
                }

                scheduleDisplay.setText(result);

            } catch (RuntimeException e) {
                scheduleDisplay.setText(
                        "Could not retrieve schedule. " + e.getMessage());
            }
        });

        // Place the date fields next to each other
        VBox startDateSection = new VBox(
                5, new Label("Start Date"), startDateField);

        VBox endDateSection = new VBox(
                5, new Label("End Date"), endDateField);

        HBox dateSection = new HBox(
                15, startDateSection, endDateSection);

        HBox.setHgrow(startDateSection, Priority.ALWAYS);
        HBox.setHgrow(endDateSection, Priority.ALWAYS);

        // Search section
        Label searchHeading = new Label("Schedule Search");
        searchHeading.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        searchHeading.setTextFill(Color.web("#174B63"));

        VBox searchSection = new VBox(
                12,
                searchHeading,
                new Label("Doctor ID"),
                doctorIdField,
                dateSection,
                scheduleButton
        );

        searchSection.setPadding(new Insets(20));
        searchSection.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 8;"
                + "-fx-border-color: #D5E1E8;"
                + "-fx-border-radius: 8;"
        );

        // Appointment results section
        Label resultsHeading = new Label("Scheduled Appointments");
        resultsHeading.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        resultsHeading.setTextFill(Color.web("#174B63"));

        VBox resultsSection = new VBox(
                15, resultsHeading, scheduleDisplay);

        resultsSection.setPadding(new Insets(20));
        resultsSection.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 8;"
                + "-fx-border-color: #D5E1E8;"
                + "-fx-border-radius: 8;"
        );

        // Footer
        Label footer = new Label("COMP-3220 | Clinic Management System");
        footer.setFont(Font.font("Arial", 11));
        footer.setTextFill(Color.GRAY);

        VBox footerSection = new VBox(footer);
        footerSection.setAlignment(Pos.CENTER);

        // Main window layout
        VBox layout = new VBox(
                20,
                title,
                subtitle,
                searchSection,
                resultsSection,
                footerSection
        );

        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: #F0F5F9;");

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);

        Scene scene = new Scene(scrollPane, 600, 650);

        stage.setTitle("Doctor");
        stage.setMinWidth(550);
        stage.setMinHeight(480);
        stage.setScene(scene);
        stage.show();
    }
}