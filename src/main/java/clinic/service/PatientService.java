package clinic.service;

import clinic.domain.Patient;
import clinic.repository.PatientRepository;

// AI-assisted implementation; review and test before submission.

public class PatientService {

    private PatientRepository patientRepository; // repository responsible for patient data persistence 

    public PatientService(PatientRepository patientRepository) { // constructor receives patient repository 
        this.patientRepository = patientRepository;
    }

    public Patient registerPatient(String name, String phone) { // method to register a new patient after validating information

        if (!validatePatient(name, phone)) { // ensure both name and phone number are provided 
            throw new IllegalArgumentException("Name and phone are required.");
        }

        Patient patient = new Patient(0, name.trim(), phone.trim()); // create patient object 

        return patientRepository.save(patient); // save and return new registered patient 
    }

    public Patient getPatient(int patientId) { // retrieves a patient using their unique patient ID
        return patientRepository.findById(patientId);
    }

    public void updatePatient(int patientId, String name, String phone) { // method to update an existing patient's information

        if (!validatePatient(name, phone)) { // validate the updated patient information
            throw new IllegalArgumentException("Name and phone are required.");
        }

        Patient patient = patientRepository.findById(patientId); // retrieve existing patient from repository 

        if (patient == null) { // ensure patient actually exists before updating information
            throw new IllegalArgumentException("Patient not found.");
        }

        patient.setName(name.trim()); // update patients name and phone number 
        patient.setPhone(phone.trim());

        patientRepository.update(patient); // save updated information to database 
    }

    private boolean validatePatient(String name, String phone) { // method that validates that neither the name or phone number is null or blank
        return name != null && !name.isBlank()
                && phone != null && !phone.isBlank();
    }
}
