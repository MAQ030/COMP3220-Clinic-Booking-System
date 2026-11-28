package clinic.domain;

import java.time.DayOfWeek;
import java.time.LocalTime; 

public class TimeSlot {
    
    private int slotId;
    private Doctor doctor;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private boolean active;

    // constructor 
    public TimeSlot(int slotId, Doctor doctor, DayOfWeek dayOfWeek, LocalTime startTime) {
        this(slotId, doctor, dayOfWeek, startTime, true);
    }

    public TimeSlot(int slotId, Doctor doctor, DayOfWeek dayOfWeek, LocalTime startTime, boolean active) {
        this.slotId = slotId;
        this.doctor = doctor;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.active = active;
    }

    // getter methods 
    public int getSlotId() {
        return slotId;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public boolean isActive() { // returns whether time slot is active 
        return active;
    }

    // to calculate the end time of a certain 30-minute time slot 
    public LocalTime getEndTime() {
        return startTime.plusMinutes(30); 
    }

} // end of TimeSlot.java 
