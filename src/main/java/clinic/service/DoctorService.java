package clinic.service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import clinic.domain.Doctor;
import clinic.domain.TimeSlot;
import clinic.repository.DoctorRepository;
import clinic.repository.TimeSlotRepository;

// This code was developed with assistance from AI.
// The code was reviewed, tested, and understood before submission.

public class DoctorService {

    private DoctorRepository doctorRepository; // repository responsible for doctor data persistence 
    private TimeSlotRepository timeSlotRepository; // repository responsible for time slot data persistence 

    public DoctorService(DoctorRepository doctorRepository, // constructor receives the required repositories 
                         TimeSlotRepository timeSlotRepository) {
        this.doctorRepository = doctorRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    public Doctor registerDoctor(String name, String specialty) { // method to register a new doctor 

        if (name == null || name.isBlank() || specialty == null || specialty.isBlank()) { // validate doctor information
            throw new IllegalArgumentException("Name and specialty are required.");
        }
        Doctor doctor = new Doctor(0, name.trim(), specialty.trim());
        return doctorRepository.save(doctor); // save doctor to database
    }

    public Doctor getDoctor(int doctorId) { // retrieves doctor by ID
        return doctorRepository.findById(doctorId);
    }

    public List<Doctor> findDoctorsBySpecialty(String specialty) { // retrieves doctor matching the requested specialty
        return doctorRepository.findBySpecialty(specialty);
    }

    public TimeSlot addTimeSlot(int doctorId, DayOfWeek day, LocalTime startTime) { // adds a new time slot to a doctor's availability 

        Doctor doctor = doctorRepository.findById(doctorId);

        if (doctor == null) { // ensure the doctor exists 
            throw new IllegalArgumentException("Doctor not found.");
        }

        // ensure a valid weekday and start time are provided 
        if (day == null || day == DayOfWeek.SATURDAY
                || day == DayOfWeek.SUNDAY || startTime == null) {
            throw new IllegalArgumentException("Enter a weekday and start time.");
        }

        if(startTime.isBefore(LocalTime.of(8, 0)) || startTime.isAfter(LocalTime.of(15, 30))) {
            throw new IllegalArgumentException("Time slots must be between 08:00 and 15:30.");  // added enforcement of clinic operating hours 
        }

        if(startTime.getMinute() % 30 != 0 || startTime.getSecond() != 0 || startTime.getNano() != 0) {
            throw new IllegalArgumentException("Time slots must begin at 30-minute intervals."); // added enforcement for 30-minute scheduling intervals 
        }

        TimeSlot timeSlot = new TimeSlot(0, doctor, day, startTime); // create and save new time slot 

        return timeSlotRepository.save(timeSlot);
    }

    public void removeTimeSlot(int slotId) { // removes a time slot from doctor's avaialbility
        timeSlotRepository.delete(slotId);
    }

    public List<TimeSlot> getDoctorTimeSlots(int doctorId) { // retrieves all time slots belonging to a certain doctor 
        return timeSlotRepository.findByDoctor(doctorId);
    }
}
