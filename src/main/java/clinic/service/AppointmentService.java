
package clinic.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import clinic.domain.Appointment;
import clinic.domain.Patient;
import clinic.domain.TimeSlot;
import clinic.repository.AppointmentRepository;
import clinic.repository.PatientRepository;
import clinic.repository.TimeSlotRepository;

// This code was developed with assistance from AI.
// Review, test, and understand the code before submission.

public class AppointmentService {

    private AppointmentRepository appointmentRepository; // repositories responsible for their respective data persistences
    private PatientRepository patientRepository;
    private TimeSlotRepository timeSlotRepository;

    // constructor receives the required repositories 
    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientRepository patientRepository,
                              TimeSlotRepository timeSlotRepository) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    public Appointment bookAppointment(int patientId, int slotId, LocalDate date) { // books appointment for a patient

        Patient patient = patientRepository.findById(patientId);
        TimeSlot timeSlot = timeSlotRepository.findById(slotId);

        if (patient == null) { // ensure patient exists 
            throw new IllegalArgumentException("Patient not found.");
        }

        if (!isSlotAvailable(timeSlot, date)) { // modified to pass retrieved time slot directly 
            throw new IllegalArgumentException("Time slot is not available.");
        }

        Appointment appointment = new Appointment(0, patient, timeSlot, date, "Booked"); // create and save appointment

        return appointmentRepository.save(appointment);
    }

    public void cancelAppointment(int appointmentId) { // cancels an existing appointment 

        Appointment appointment = appointmentRepository.findById(appointmentId);

        if (appointment == null) { // first ensure that the appointment exists 
            throw new IllegalArgumentException("Appointment not found.");
        }

        if("Cancelled".equals(appointment.getStatus())) { // added prevention for repeat cancellations
            throw new IllegalArgumentException("Appointment is already cancelled.");
        }

        if(appointment.getDate().atTime(appointment.getTimeSlot().getStartTime()).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Past appointments cannot be cancelled."); // added prevention for cancelling past appointments
        }

        appointment.cancel(); // update appointment status and save changes 
        appointmentRepository.update(appointment);
    }

    public List<Appointment> getPatientAppointment(int patientId) { // find all appointments belonging to specific patient
        return appointmentRepository.findByPatient(patientId);
    }

    public List<Appointment> getDoctorAppointment(int doctorId,
                                                  LocalDate startDate,
                                                  LocalDate endDate) {
        
        if(startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Enter a valid date range.");  // added validation for requested date range 
        }

        return appointmentRepository.findByDoctor(doctorId, startDate, endDate);
    }

    public List<TimeSlot> getAvailableSlots(int doctorId, LocalDate date) { // retrieves available time slots for a doctor on a specific date

        List<TimeSlot> availableSlots = new ArrayList<>();
        List<TimeSlot> timeSlots = timeSlotRepository.findByDoctor(doctorId);

        for (TimeSlot timeSlot : timeSlots) { // check each time slot for availability 
            if (isSlotAvailable(timeSlot, date)) { // MODIFIED to avoid retrieving same time slot again
                availableSlots.add(timeSlot);
            }
        }

        return availableSlots;
    }

    private boolean isSlotAvailable(TimeSlot timeSlot, LocalDate date) { // determines whether a time slot is available for booking

        if (timeSlot == null || date == null) { // ensure time slot and date are valid 
            return false;
        }

        if(!timeSlot.isActive()) { // added prevention of booking inactive time slots 
            return false;
        }

        if (timeSlot.getDayOfWeek() != date.getDayOfWeek()) { // ensure date matches doctor's weekly availability 
            return false;
        }

        if(date.atTime(timeSlot.getStartTime()).isBefore(LocalDateTime.now())) { // ADDED prevention for booking appointments in the past 
            return false;
        }

        return !appointmentRepository.isSlotBooked(timeSlot.getSlotId(), date); // ensure time slot has not been booked already
    }
}
