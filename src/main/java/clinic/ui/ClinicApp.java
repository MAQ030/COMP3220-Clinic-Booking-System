// This code was developed with assistance from AI.
// Review, test, and understand the code before submission.

package clinic.ui;

import clinic.database.DatabaseManager;
import clinic.repository.*;
import clinic.service.*;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.CornerRadii;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.layout.VBox;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class ClinicApp extends Application {

    @Override
    public void start(Stage stage) {

        // Initialize the database
        DatabaseManager databaseManager =
                new DatabaseManager("jdbc:sqlite:clinic.db");

        databaseManager.initializeDatabase();

        // Create repositories
        PatientRepository patientRepository =
                new SQLitePatientRepository(databaseManager);

        DoctorRepository doctorRepository =
                new SQLiteDoctorRepository(databaseManager);

        TimeSlotRepository timeSlotRepository =
                new SQLiteTimeSlotRepository(databaseManager);

        AppointmentRepository appointmentRepository =
                new SQLiteAppointmentRepository(databaseManager);

        // Create services
        PatientService patientService =
                new PatientService(patientRepository);

        DoctorService doctorService =
                new DoctorService(doctorRepository, timeSlotRepository);

        AppointmentService appointmentService =
                new AppointmentService(appointmentRepository,
                        patientRepository, timeSlotRepository);

        // Create views
        PatientView patientView =
                new PatientView(patientService, doctorService,
                        appointmentService);

        DoctorView doctorView =
                new DoctorView(doctorService, appointmentService);

        ReceptionistView receptionistView =
                new ReceptionistView(patientService, doctorService,
                        appointmentService);

        // Create main menu
        Label title = new Label("Clinic Appointment Booking System");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#174B63"));

        Label subtitle = new Label("Please select your role to continue.");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.DIMGRAY);

        Button patientButton = new Button("Patient");
        Button doctorButton = new Button("Doctor");
        Button receptionistButton = new Button("Receptionist");

        for(Button button : new Button[] {patientButton, doctorButton, receptionistButton}) {
            button.setPrefWidth(240);
            button.setPrefHeight(45);
            button.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        }

        Label patientDescription = new Label("Manage your profile and appointments");
        Label doctorDescription = new Label("View schedules and patient information");
        Label receptionistDescription = new Label("Manage patients, doctors and appointments");

        for (Label label: new Label[] {patientDescription, doctorDescription, receptionistDescription}) {
            label.setFont(Font.font("Arial", 12));
            label.setTextFill(Color.DIMGRAY);
        }

        patientButton.setOnAction(event -> patientView.show());
        doctorButton.setOnAction(event -> doctorView.show());
        receptionistButton.setOnAction(event -> receptionistView.show());

        VBox patientSection = new VBox(5, patientButton, patientDescription);
        VBox doctorSection = new VBox(5, doctorButton, doctorDescription);
        VBox receptionistSection = new VBox(5, receptionistButton, receptionistDescription);

        patientSection.setAlignment(Pos.CENTER);
        doctorSection.setAlignment(Pos.CENTER);
        receptionistSection.setAlignment(Pos.CENTER);

        Label footer = new Label("COMP-3220 | Clinic Management System");
        footer.setFont(Font.font("Arial", 11));
        footer.setTextFill(Color.GRAY);

        VBox layout = new VBox(
                20,
                title, 
                subtitle,
                patientSection,
                doctorSection,
                receptionistSection,
                footer
        );

        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.setBackground(new Background(
            new BackgroundFill(
                    Color.web("#F0F5F9"), 
                    CornerRadii.EMPTY,
                    Insets.EMPTY
            )
        ));
        
        Scene scene = new Scene(layout, 600, 500);

        stage.setTitle("Clinic Appointment Booking System");
        stage.setMinWidth(550);
        stage.setMinHeight(480);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}