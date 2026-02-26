package ro.awj.drivingschool.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.awj.drivingschool.dto.EventSlotForm;
import ro.awj.drivingschool.model.EventSlot;
import ro.awj.drivingschool.model.EventType;
import ro.awj.drivingschool.repo.EventSlotRepo;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventSlotService {

    private final EventSlotRepo slotRepo;

    public EventSlotService(EventSlotRepo slotRepo) {
        this.slotRepo = slotRepo;
    }

    public List<EventSlot> getAll() {
        return slotRepo.findAll();
    }

    public List<EventSlot> getUpcomingByType(EventType type) {
        return slotRepo.findByTypeOrderByStartTimeAsc(type)
                .stream()
                .filter(s -> s.getStartTime().isAfter(LocalDateTime.now()))
                .toList();
    }

    public EventSlot getById(Long id) {
        return slotRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));
    }

    @Transactional
    public void create(EventSlotForm form) {
        validateTimes(form.getStartTime(), form.getEndTime());

        EventSlot slot = new EventSlot();
        slot.setType(form.getType());
        slot.setStartTime(form.getStartTime());
        slot.setEndTime(form.getEndTime());
        slot.setCapacity(form.getCapacity());
        slotRepo.save(slot);
    }

    @Transactional
    public void update(Long id, EventSlotForm form) {
        validateTimes(form.getStartTime(), form.getEndTime());

        EventSlot slot = getById(id);
        slot.setType(form.getType());
        slot.setStartTime(form.getStartTime());
        slot.setEndTime(form.getEndTime());
        slot.setCapacity(form.getCapacity());
    }

    @Transactional
    public void delete(Long id) {
        slotRepo.deleteById(id);
    }

    private void validateTimes(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) return;
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
    }
}
