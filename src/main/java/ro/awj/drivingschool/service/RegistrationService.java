/** Clasa pentru logica de business a inregistrarilor (aplicare, anulare, validari: capacitate, suprapuneri).
 * @author Constantin Calin
 * @version 11.01.2026
 */


package ro.awj.drivingschool.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.awj.drivingschool.model.EventRegistration;
import ro.awj.drivingschool.model.EventSlot;
import ro.awj.drivingschool.model.Student;
import ro.awj.drivingschool.repo.EventRegistrationRepo;
import ro.awj.drivingschool.repo.EventSlotRepo;
import ro.awj.drivingschool.repo.StudentRepo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RegistrationService {

    private final EventRegistrationRepo regRepo;
    private final EventSlotRepo slotRepo;
    private final StudentRepo studentRepo;

    public RegistrationService(EventRegistrationRepo regRepo, EventSlotRepo slotRepo, StudentRepo studentRepo) {
        this.regRepo = regRepo;
        this.slotRepo = slotRepo;
        this.studentRepo = studentRepo;
    }

    public List<EventRegistration> myRegistrations(String username) {
        Student s = studentRepo.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        return regRepo.findByStudentIdOrderByCreatedAtDesc(s.getId());
    }

    public long takenSeats(Long slotId) {
        return regRepo.countBySlotIdAndCanceledFalse(slotId);
    }

    // ---- helpers for UI ----
    public boolean hasActiveRegistration(Long studentId, Long slotId) {
        Optional<EventRegistration> r = regRepo.findByStudentIdAndSlotId(studentId, slotId);
        return r.isPresent() && !r.get().isCanceled();
    }

    public boolean hasCanceledRegistration(Long studentId, Long slotId) {
        Optional<EventRegistration> r = regRepo.findByStudentIdAndSlotId(studentId, slotId);
        return r.isPresent() && r.get().isCanceled();
    }
    // ------------------------

    @Transactional
    public void apply(String username, Long slotId) {
        Student s = studentRepo.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        EventSlot slot = slotRepo.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (slot.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("You cannot apply to a past slot");
        }

        // Block overlapping events (lesson/exam overlap)
        ensureNoOverlap(s.getId(), slot);

        Optional<EventRegistration> existingOpt = regRepo.findByStudentIdAndSlotId(s.getId(), slotId);

        if (existingOpt.isPresent()) {
            EventRegistration existing = existingOpt.get();

            if (!existing.isCanceled()) {
                throw new IllegalArgumentException("You already applied to this slot");
            }

            long taken = regRepo.countBySlotIdAndCanceledFalse(slotId);
            if (taken >= slot.getCapacity()) {
                throw new IllegalArgumentException("This slot is full");
            }

            existing.setCanceled(false);
            return;
        }

        long taken = regRepo.countBySlotIdAndCanceledFalse(slotId);
        if (taken >= slot.getCapacity()) {
            throw new IllegalArgumentException("This slot is full");
        }

        EventRegistration reg = new EventRegistration();
        reg.setStudent(s);
        reg.setSlot(slot);
        reg.setCanceled(false);

        regRepo.save(reg);
    }

    @Transactional
    public void cancelMyRegistration(String username, Long regId) {
        Student s = studentRepo.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        EventRegistration reg = regRepo.findById(regId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found"));

        if (!reg.getStudent().getId().equals(s.getId())) {
            throw new IllegalArgumentException("Not your registration");
        }

        if (reg.getSlot().getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("You cannot cancel an event that already started");
        }

        reg.setCanceled(true);
    }

    public List<EventRegistration> allRegistrations() {
        return regRepo.findAll();
    }

    private void ensureNoOverlap(Long studentId, EventSlot newSlot) {
        List<EventRegistration> active = regRepo.findByStudentIdAndCanceledFalse(studentId);

        for (EventRegistration r : active) {
            EventSlot s = r.getSlot();

            // ignore same slot
            if (s.getId().equals(newSlot.getId())) continue;

            boolean overlaps =
                    newSlot.getStartTime().isBefore(s.getEndTime()) &&
                            s.getStartTime().isBefore(newSlot.getEndTime());

            if (overlaps) {
                throw new IllegalArgumentException(
                        "This slot overlaps with another scheduled event: " +
                                s.getType() + " " + s.getStartTime() + " - " + s.getEndTime()
                );
            }
        }
    }
}
