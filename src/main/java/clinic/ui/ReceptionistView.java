// This code was developed with assistance from AI.
// Review, test, and understand the code before submission.

package clinic.ui;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import clinic.domain.Patient;
import clinic.domain.Doctor;
import clinic.domain.TimeSlot;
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

public class ReceptionistView {

    private PatientService patientService;
    private DoctorService doctorService;
    private AppointmentService appointmentService;

    public ReceptionistView(PatientService patientService,
                            DoctorService doctorService,
                            AppointmentService appointmentService) {

        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    public void show() {

        Stage stage = new Stage();

        // Page heading
        Label title = new Label("Receptionist Dashboard");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#174B63"));

        Label subtitle = new Label(
                "Manage patients, doctors, availability and appointments.");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.DIMGRAY);
        subtitle.setWrapText(true);

        // Patient registration

        TextField nameField = new TextField();
        nameField.setPromptText("Enter full name");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Enter phone number");

        Button registerButton = new Button("Register Patient");
        Label patientDisplay = new Label();

        registerButton.setOnAction(event -> {

            try {
                Patient patient = patientService.registerPatient(
                        nameField.getText(), phoneField.getText());

                patientDisplay.setText(
                        "Patient ID: " + patient.getPatientId()
                        + "\nName: " + patient.getName()
                        + "\nPhone: " + patient.getPhone());

                nameField.clear();
                phoneField.clear();

            } catch (RuntimeException e) {
                patientDisplay.setText(
                        "Could not register patient: " + e.getMessage());
            }
        });

        // Doctor registration

        TextField doctorNameField = new TextField();
        doctorNameField.setPromptText("Enter doctor name");

        TextField specialtyField = new TextField();
        specialtyField.setPromptText("Enter specialty");

        Button registerDoctorButton = new Button("Register Doctor");
        Label doctorDisplay = new Label();

        registerDoctorButton.setOnAction(event -> {

            String name = doctorNameField.getText().trim();
            String specialty = specialtyField.getText().trim();

            if (name.isEmpty() || specialty.isEmpty()) {
                doctorDisplay.setText("Enter name and specialty.");
                return;
            }

            try {
                Doctor doctor = doctorService.registerDoctor(name, specialty);

                doctorDisplay.setText(
                        "Doctor ID: " + doctor.getDoctorId()
                        + "\nName: " + doctor.getName()
                        + "\nSpecialty: " + doctor.getSpecialty());

                doctorNameField.clear();
                specialtyField.clear();

            } catch (RuntimeException e) {
                doctorDisplay.setText(
                        "Could not register doctor: " + e.getMessage());
            }
        });

        // Doctor availability

        TextField doctorIdField = new TextField();
        doctorIdField.setPromptText("Enter doctor ID");

        TextField dayField = new TextField();
        dayField.setPromptText("MONDAY");

        TextField timeField = new TextField();
        timeField.setPromptText("09:00");

        TextField slotIdField = new TextField();
        slotIdField.setPromptText("Enter slot ID");

        Button addSlotButton = new Button("Add Time Slot");
        Button viewSlotsButton = new Button("View Time Slots");
        Button removeSlotButton = new Button("Remove Time Slot");

        TextArea slotDisplay = new TextArea();
        slotDisplay.setEditable(false);
        slotDisplay.setWrapText(true);
        slotDisplay.setPrefRowCount(8);
        slotDisplay.setFont(Font.font("Arial", 14));

        addSlotButton.setOnAction(event -> {

            try {
                int doctorId = Integer.parseInt(doctorIdField.getText());

                DayOfWeek day = DayOfWeek.valueOf(
                        dayField.getText().trim().toUpperCase());

                LocalTime time = LocalTime.parse(timeField.getText());

                TimeSlot slot = doctorService.addTimeSlot(
                        doctorId, day, time);

                slotDisplay.setText(
                        "Time slot added. ID: " + slot.getSlotId());

            } catch (RuntimeException e) {
                slotDisplay.setText("Could not add time slot: "
                        + e.getMessage());
            }
        });

        viewSlotsButton.setOnAction(event -> {

            try {
                int doctorId = Integer.parseInt(doctorIdField.getText());

                List<TimeSlot> slots =
                        doctorService.getDoctorTimeSlots(doctorId);

                String result = "";

                for (TimeSlot slot : slots) {
                    result = result
                            + "Slot ID: " + slot.getSlotId()
                            + " | " + slot.getDayOfWeek()
                            + " | " + slot.getStartTime()
                            + " - " + slot.getEndTime()
                            + "\n";
                }

                if (result.isEmpty()) {
                    result = "No time slots found.";
                }

                slotDisplay.setText(result);

            } catch (RuntimeException e) {
                slotDisplay.setText("Could not retrieve time slots.");
            }
        });

        removeSlotButton.setOnAction(event -> {

            try {
                int slotId = Integer.parseInt(slotIdField.getText());

                doctorService.removeTimeSlot(slotId);

                slotDisplay.setText("Time slot removed.");

            } catch (RuntimeException e) {
                slotDisplay.setText("Could not remove time slot.");
            }
        });

        // Appointment management

        TextField appointmentIdField = new TextField();
        appointmentIdField.setPromptText("Enter appointment ID");

        Button cancelAppointmentButton =
                new Button("Cancel Appointment");

        Label appointmentDisplay = new Label();

        cancelAppointmentButton.setOnAction(event -> {

            try {
                int appointmentId =
                        Integer.parseInt(appointmentIdField.getText());

                appointmentService.cancelAppointment(appointmentId);

                appointmentDisplay.setText(
                        "Appointment cancelled successfully.");

                appointmentIdField.clear();

            } catch (RuntimeException e) {
                appointmentDisplay.setText(
                        "Could not cancel appointment: " + e.getMessage());
            }
        });

        // Consistent input field styling

        for (TextField field : new TextField[] {
                nameField, phoneField, doctorNameField, specialtyField,
                doctorIdField, dayField, timeField, slotIdField,
                appointmentIdField}) {

            field.setPrefHeight(35);
            field.setFont(Font.font("Arial", 14));
        }

        // Consistent button styling

        for (Button button : new Button[] {
                registerButton, registerDoctorButton, addSlotButton,
                viewSlotsButton, removeSlotButton,
                cancelAppointmentButton}) {

            button.setFont(Font.font("Arial", FontWeight.BOLD, 15));
            button.setPrefHeight(40);
            button.setMaxWidth(Double.MAX_VALUE);
        }

        // Display message styling

        for (Label label : new Label[] {
                patientDisplay, doctorDisplay,
                appointmentDisplay}) {

            label.setFont(Font.font("Arial", 14));
            label.setWrapText(true);
            label.setMinHeight(Label.USE_PREF_SIZE);
            label.setMaxHeight(Double.MAX_VALUE);
        }

        // Section headings

        Label patientHeading = new Label("Patient Registration");
        Label doctorHeading = new Label("Doctor Registration");
        Label availabilityHeading = new Label("Doctor Availability");
        Label appointmentHeading = new Label("Appointment Management");

        for (Label heading : new Label[] {
                patientHeading, doctorHeading,
                availabilityHeading, appointmentHeading}) {

            heading.setFont(Font.font("Arial", FontWeight.BOLD, 18));
            heading.setTextFill(Color.web("#174B63"));
        }

        // Patient registration layout

        VBox patientNameSection = new VBox(
                5, new Label("Patient Name"), nameField);

        VBox phoneSection = new VBox(
                5, new Label("Phone Number"), phoneField);

        HBox patientFields = new HBox(
                15, patientNameSection, phoneSection);

        HBox.setHgrow(patientNameSection, Priority.ALWAYS);
        HBox.setHgrow(phoneSection, Priority.ALWAYS);

        VBox patientSection = new VBox(
                12,
                patientHeading,
                patientFields,
                registerButton,
                patientDisplay
        );

        // Doctor registration layout

        VBox doctorNameSection = new VBox(
                5, new Label("Doctor Name"), doctorNameField);

        VBox specialtySection = new VBox(
                5, new Label("Specialty"), specialtyField);

        HBox doctorFields = new HBox(
                15, doctorNameSection, specialtySection);

        HBox.setHgrow(doctorNameSection, Priority.ALWAYS);
        HBox.setHgrow(specialtySection, Priority.ALWAYS);

        VBox doctorSection = new VBox(
                12,
                doctorHeading,
                doctorFields,
                registerDoctorButton,
                doctorDisplay
        );

        // Doctor availability layout

        VBox daySection = new VBox(
                5, new Label("Day"), dayField);

        VBox timeSection = new VBox(
                5, new Label("Start Time"), timeField);

        HBox availabilityFields = new HBox(
                15, daySection, timeSection);

        HBox.setHgrow(daySection, Priority.ALWAYS);
        HBox.setHgrow(timeSection, Priority.ALWAYS);

        HBox availabilityButtons = new HBox(
                15, addSlotButton, viewSlotsButton);

        HBox.setHgrow(addSlotButton, Priority.ALWAYS);
        HBox.setHgrow(viewSlotsButton, Priority.ALWAYS);

        VBox availabilitySection = new VBox(
                12,
                availabilityHeading,
                new Label("Doctor ID"),
                doctorIdField,
                availabilityFields,
                availabilityButtons,
                new Separator(),
                new Label("Slot ID"),
                slotIdField,
                removeSlotButton,
                slotDisplay
        );

        // Appointment management layout

        VBox appointmentSection = new VBox(
                12,
                appointmentHeading,
                new Label("Appointment ID"),
                appointmentIdField,
                cancelAppointmentButton,
                appointmentDisplay
        );

        // Apply the same panel style to every section

        for (VBox section : new VBox[] {
                patientSection, doctorSection,
                availabilitySection, appointmentSection}) {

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

        Button patientNavButton = new Button("Register Patient");
        Button doctorNavButton = new Button("Register Doctor");
        Button availabilityNavButton = new Button("Availability");
        Button appointmentNavButton = new Button("Appointments");

        for (Button button: new Button[] {patientNavButton, doctorNavButton, availabilityNavButton, appointmentNavButton}) {
            button.setFont(Font.font("Arial", FontWeight.BOLD, 13));
            button.setPrefHeight(35);
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
        }

        HBox navigationBar = new HBox(10, patientNavButton, doctorNavButton, availabilityNavButton, appointmentNavButton);
        navigationBar.setAlignment(Pos.CENTER);

        // Main window layout

        VBox layout = new VBox(
                20,
                title,
                subtitle,
                navigationBar,
                patientSection,
                doctorSection,
                availabilitySection,
                appointmentSection,
                footerSection
        );

        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: #F0F5F9;");

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);

        patientNavButton.setOnAction(event -> scrollToSection(scrollPane, layout, patientSection));
        doctorNavButton.setOnAction(event -> scrollToSection(scrollPane, layout, doctorSection));
        availabilityNavButton.setOnAction(event -> scrollToSection(scrollPane, layout, availabilitySection));
        appointmentNavButton.setOnAction(event -> scrollToSection(scrollPane, layout, appointmentSection));

        Scene scene = new Scene(scrollPane, 700, 700);

        stage.setTitle("Receptionist");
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