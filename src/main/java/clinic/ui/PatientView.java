// This code was developed with assistance from AI.
// Review, test, and understand the code before submission.

package clinic.ui;

import java.time.LocalDate;
import java.util.List;

import clinic.domain.Patient;
import clinic.domain.Doctor;
import clinic.domain.TimeSlot;
import clinic.domain.Appointment;

import clinic.service.PatientService;
import clinic.service.DoctorService;
import clinic.service.AppointmentService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.control.TextArea;

public class PatientView {

    private PatientService patientService;
    private DoctorService doctorService;
    private AppointmentService appointmentService;

    public PatientView(PatientService patientService,
                       DoctorService doctorService,
                       AppointmentService appointmentService) {

        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    public void show() {

        Stage stage = new Stage();

        // Page heading

        Label title = new Label("Patient Dashboard");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#174B63"));

        Label subtitle = new Label(
                "Manage your profile, find doctors and book appointments.");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.DIMGRAY);
        subtitle.setWrapText(true);

        // Patient profile

        TextField patientIdField = new TextField();
        patientIdField.setPromptText("Enter patient ID");

        TextField nameField = new TextField();
        nameField.setPromptText("Enter full name");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Enter phone number");

        Button viewProfileButton = new Button("View Profile");
        Button updateProfileButton = new Button("Update Profile");
        Button registerButton = new Button("Register Patient");

        Label profileDisplay = new Label();

        registerButton.setOnAction(event -> {

            try {
                Patient patient = patientService.registerPatient(
                        nameField.getText(), phoneField.getText());

                patientIdField.setText(
                        String.valueOf(patient.getPatientId()));

                profileDisplay.setText(
                        "Registration successful. Patient ID: "
                        + patient.getPatientId());

            } catch (RuntimeException e) {
                profileDisplay.setText(
                        "Could not register patient: " + e.getMessage());
            }
        });

        viewProfileButton.setOnAction(event -> {

            try {
                int patientId =
                        Integer.parseInt(patientIdField.getText());

                Patient patient = patientService.getPatient(patientId);

                if (patient == null) {
                    profileDisplay.setText("Patient not found.");
                    return;
                }

                nameField.setText(patient.getName());
                phoneField.setText(patient.getPhone());

                profileDisplay.setText("Patient information loaded.");

            } catch (RuntimeException e) {
                profileDisplay.setText(
                        "Could not load patient: " + e.getMessage());
            }
        });

        updateProfileButton.setOnAction(event -> {

            try {
                int patientId =
                        Integer.parseInt(patientIdField.getText());

                patientService.updatePatient(patientId,
                        nameField.getText(), phoneField.getText());

                profileDisplay.setText("Profile updated.");

            } catch (RuntimeException e) {
                profileDisplay.setText(
                        "Could not update profile: " + e.getMessage());
            }
        });

        // Find doctors

        TextField specialtyField = new TextField();
        specialtyField.setPromptText("Enter medical specialty");

        Button searchButton = new Button("Find Doctors");
        TextArea doctorDisplay = new TextArea();

        searchButton.setOnAction(event -> {

            try {
                List<Doctor> doctors =
                        doctorService.findDoctorsBySpecialty(
                                specialtyField.getText().trim());

                String result = "";

                for (Doctor doctor : doctors) {
                    result = result
                            + "Doctor ID: " + doctor.getDoctorId()
                            + " | " + doctor.getName()
                            + " | " + doctor.getSpecialty() + "\n";
                }

                if (result.isEmpty()) {
                    result = "No doctors found.";
                }

                doctorDisplay.setText(result);

            } catch (RuntimeException e) {
                doctorDisplay.setText("Could not find doctors.");
            }
        });

        // Available time slots

        TextField doctorIdField = new TextField();
        doctorIdField.setPromptText("Enter doctor ID");

        TextField dateField = new TextField();
        dateField.setPromptText("YYYY-MM-DD");

        TextField slotIdField = new TextField();
        slotIdField.setPromptText("Enter available slot ID");

        Button availableButton = new Button("View Available Slots");
        TextArea slotDisplay = new TextArea();

        availableButton.setOnAction(event -> {

            try {
                int doctorId =
                        Integer.parseInt(doctorIdField.getText());

                LocalDate date =
                        LocalDate.parse(dateField.getText());

                List<TimeSlot> slots =
                        appointmentService.getAvailableSlots(
                                doctorId, date);

                String result = "";

                for (TimeSlot slot : slots) {
                    result = result
                            + "Slot ID: " + slot.getSlotId()
                            + " | " + slot.getStartTime()
                            + " - " + slot.getEndTime() + "\n";
                }

                if (result.isEmpty()) {
                    result = "No available slots.";
                }

                slotDisplay.setText(result);

            } catch (RuntimeException e) {
                slotDisplay.setText(
                        "Could not retrieve available slots.");
            }
        });

        // Book appointments

        Button bookButton = new Button("Book Appointment");

        Label bookingDisplay = new Label();
        TextArea appointmentDisplay = new TextArea();

        bookButton.setOnAction(event -> {

            try {
                int patientId =
                        Integer.parseInt(patientIdField.getText());

                int doctorId =
                        Integer.parseInt(doctorIdField.getText());

                int slotId =
                        Integer.parseInt(slotIdField.getText());

                LocalDate date =
                        LocalDate.parse(dateField.getText());

                // Verify that the selected slot belongs to the doctor
                boolean validSlot = false;

                for (TimeSlot slot :
                        doctorService.getDoctorTimeSlots(doctorId)) {

                    if (slot.getSlotId() == slotId) {
                        validSlot = true;
                        break;
                    }
                }

                if (!validSlot) {
                    bookingDisplay.setText(
                            "Time slot does not belong to the selected "
                            + "doctor's active availability.");
                    return;
                }

                Appointment appointment =
                        appointmentService.bookAppointment(
                                patientId, slotId, date);

                bookingDisplay.setText(
                        "Appointment booked. ID: "
                        + appointment.getAppointmentId());

            } catch (RuntimeException e) {
                bookingDisplay.setText(
                        "Could not book appointment: " + e.getMessage());
            }
        });

        // View appointments

        Button viewButton = new Button("View My Appointments");

        viewButton.setOnAction(event -> {

            try {
                int patientId =
                        Integer.parseInt(patientIdField.getText());

                List<Appointment> appointments =
                        appointmentService.getPatientAppointment(
                                patientId);

                String result = "";

                for (Appointment appointment : appointments) {
                    result = result
                            + "ID: " + appointment.getAppointmentId()
                            + " | "
                            + appointment.getTimeSlot().getDoctor().getName()
                            + " | " + appointment.getDate()
                            + " | "
                            + appointment.getTimeSlot().getStartTime()
                            + " | " + appointment.getStatus() + "\n";
                }

                if (result.isEmpty()) {
                    result = "No appointments found.";
                }

                appointmentDisplay.setText(result);

            } catch (RuntimeException e) {
                appointmentDisplay.setText(
                        "Could not retrieve appointments.");
            }
        });

        // Cancel appointments

        TextField appointmentIdField = new TextField();
        appointmentIdField.setPromptText("Enter appointment ID");

        Button cancelButton = new Button("Cancel Appointment");

        cancelButton.setOnAction(event -> {

            try {
                int patientId =
                        Integer.parseInt(patientIdField.getText());

                int appointmentId =
                        Integer.parseInt(appointmentIdField.getText());

                List<Appointment> appointments =
                        appointmentService.getPatientAppointment(
                                patientId);

                boolean found = false;

                for (Appointment appointment : appointments) {

                    if (appointment.getAppointmentId() == appointmentId) {
                        found = true;
                    }
                }

                if (!found) {
                    appointmentDisplay.setText("Appointment not found.");
                    return;
                }

                appointmentService.cancelAppointment(appointmentId);

                appointmentDisplay.setText("Appointment cancelled.");

            } catch (RuntimeException e) {
                appointmentDisplay.setText(
                        "Could not cancel appointment: " + e.getMessage());
            }
        });

        // Consistent input field styling

        for (TextField field : new TextField[] {
                patientIdField, nameField, phoneField,
                specialtyField, doctorIdField, dateField,
                slotIdField, appointmentIdField}) {

            field.setPrefHeight(35);
            field.setFont(Font.font("Arial", 14));
        }

        // Consistent button styling

        for (Button button : new Button[] {
                viewProfileButton, updateProfileButton,
                registerButton, searchButton, availableButton,
                bookButton, viewButton, cancelButton}) {

            button.setFont(Font.font("Arial", FontWeight.BOLD, 15));
            button.setPrefHeight(40);
            button.setMaxWidth(Double.MAX_VALUE);
        }

        // Display message styling

        for (Label label : new Label[] {
                profileDisplay,
                bookingDisplay}) {

            label.setFont(Font.font("Arial", 14));
            label.setWrapText(true);
            label.setMinHeight(Label.USE_PREF_SIZE);
            label.setMaxHeight(Double.MAX_VALUE);
        }

        for(TextArea area : new TextArea[] {doctorDisplay, slotDisplay, appointmentDisplay}) {
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefRowCount(6);
        area.setFont(Font.font("Arial", 14)); 
    }

        // Section headings

        Label profileHeading = new Label("Patient Profile");
        Label doctorsHeading = new Label("Find Doctors");
        Label bookingHeading = new Label("Appointment Booking");
        Label appointmentsHeading = new Label("My Appointments");

        for (Label heading : new Label[] {
                profileHeading, doctorsHeading,
                bookingHeading, appointmentsHeading}) {

            heading.setFont(Font.font("Arial", FontWeight.BOLD, 18));
            heading.setTextFill(Color.web("#174B63"));
        }

        // Patient profile layout

        HBox patientIdSection = new HBox(
                15, patientIdField, viewProfileButton);

        patientIdSection.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(patientIdField, Priority.ALWAYS);

        VBox nameSection = new VBox(
                5, new Label("Full Name"), nameField);

        VBox phoneSection = new VBox(
                5, new Label("Phone Number"), phoneField);

        HBox profileFields = new HBox(
                15, nameSection, phoneSection);

        HBox.setHgrow(nameSection, Priority.ALWAYS);
        HBox.setHgrow(phoneSection, Priority.ALWAYS);

        HBox profileButtons = new HBox(
                15, registerButton, updateProfileButton);

        HBox.setHgrow(registerButton, Priority.ALWAYS);
        HBox.setHgrow(updateProfileButton, Priority.ALWAYS);

        Label profileHelp = new Label(
                "New patient? Enter your name and phone number to register.");
        profileHelp.setFont(Font.font("Arial", 12));
        profileHelp.setTextFill(Color.DIMGRAY);
        profileHelp.setWrapText(true);

        VBox profileSection = new VBox(
                12,
                profileHeading,
                new Label("Patient ID"),
                patientIdSection,
                new Separator(),
                profileHelp,
                profileFields,
                profileButtons,
                profileDisplay
        );

        // Find doctors layout

        VBox doctorsSection = new VBox(
                12,
                doctorsHeading,
                new Label("Specialty"),
                specialtyField,
                searchButton,
                doctorDisplay
        );

        // Appointment booking layout

        VBox doctorIdSection = new VBox(
                5, new Label("Doctor ID"), doctorIdField);

        VBox dateSection = new VBox(
                5, new Label("Appointment Date"), dateField);

        HBox bookingFields = new HBox(
                15, doctorIdSection, dateSection);

        HBox.setHgrow(doctorIdSection, Priority.ALWAYS);
        HBox.setHgrow(dateSection, Priority.ALWAYS);

        VBox bookingSection = new VBox(
                12,
                bookingHeading,
                bookingFields,
                availableButton,
                slotDisplay,
                new Separator(),
                new Label("Slot ID"),
                slotIdField,
                bookButton,
                bookingDisplay
        );

        // My appointments layout

        VBox appointmentsSection = new VBox(
                12,
                appointmentsHeading,
                viewButton,
                new Separator(),
                new Label("Appointment ID"),
                appointmentIdField,
                cancelButton,
                appointmentDisplay
        );

        // Apply consistent panel styling

        for (VBox section : new VBox[] {
                profileSection, doctorsSection,
                bookingSection, appointmentsSection}) {

            section.setPadding(new Insets(20));

            section.setStyle(
                    "-fx-background-color: white;"
                    + "-fx-background-radius: 8;"
                    + "-fx-border-color: #D5E1E8;"
                    + "-fx-border-radius: 8;"
            );
        }

        // Footer

        Label footer = new Label(
                "COMP-3220 | Clinic Management System");

        footer.setFont(Font.font("Arial", 11));
        footer.setTextFill(Color.GRAY);

        VBox footerSection = new VBox(footer);
        footerSection.setAlignment(Pos.CENTER);

        // Main window layout

        Button profileNavButton = new Button("Patient Profile");
        Button doctorsNavButton = new Button("Find Doctors");
        Button bookingNavButton = new Button("Book Appointment");
        Button appointmentsNavButton = new Button("My Appointments");

        for (Button button : new Button[] {profileNavButton, doctorsNavButton, bookingNavButton, appointmentsNavButton}) {
            button.setFont(Font.font("Arial", FontWeight.BOLD, 13));
            button.setPrefHeight(35);
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
        }

        HBox navigationBar = new HBox(10, profileNavButton, doctorsNavButton, bookingNavButton, appointmentsNavButton);
        navigationBar.setAlignment(Pos.CENTER);

        VBox layout = new VBox(
                20,
                title,
                subtitle,
                navigationBar,
                profileSection,
                doctorsSection,
                bookingSection,
                appointmentsSection,
                footerSection
        );

        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: #F0F5F9;");

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);

        // scroll to selected section
        profileNavButton.setOnAction(event -> scrollToSection(scrollPane, layout, profileSection));
        doctorsNavButton.setOnAction(event -> scrollToSection(scrollPane, layout, doctorsSection));
        bookingNavButton.setOnAction(event -> scrollToSection(scrollPane, layout, bookingSection));
        appointmentsNavButton.setOnAction(event -> scrollToSection(scrollPane, layout, appointmentsSection));

        Scene scene = new Scene(scrollPane, 700, 700);

        stage.setTitle("Patient");
        stage.setMinWidth(600);
        stage.setMinHeight(480);
        stage.setScene(scene);
        stage.show();
    }

    private void scrollToSection(ScrollPane scrollPane, VBox layout, VBox section) {
        double contentHeight = layout.getBoundsInLocal().getHeight();
        double viewportHeight = scrollPane.getViewportBounds().getHeight();
        double scrollableHeight = contentHeight - viewportHeight;

        if (scrollableHeight > 0) {
            double position = section.getBoundsInParent().getMinY();
            scrollPane.setVvalue(Math.max(0, Math.min(1, position / scrollableHeight)));
        }
    }

}