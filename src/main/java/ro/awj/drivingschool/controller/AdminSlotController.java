/** Clasa pentru administrarea sloturilor (listare, creare, editare, stergere/confirmare).
 * @author Constantin Calin
 * @version 12.01.2026
 */



package ro.awj.drivingschool.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ro.awj.drivingschool.dto.EventSlotForm;
import ro.awj.drivingschool.model.EventSlot;
import ro.awj.drivingschool.model.EventType;
import ro.awj.drivingschool.repo.EventRegistrationRepo;
import ro.awj.drivingschool.repo.EventSlotRepo;

import java.util.Arrays;

@Controller
@RequestMapping("/admin")
public class AdminSlotController {

    private final EventSlotRepo slotRepo;
    private final EventRegistrationRepo registrationRepo;

    public AdminSlotController(EventSlotRepo slotRepo, EventRegistrationRepo registrationRepo) {
        this.slotRepo = slotRepo;
        this.registrationRepo = registrationRepo;
    }

    // LIST
    @GetMapping("/slots")
    public String list(Model model) {
        model.addAttribute("slots", slotRepo.findAll());
        return "admin/slots_list";
    }

    // CREATE (GET)
    @GetMapping("/slots/new")
    public String createForm(Model model) {
        model.addAttribute("form", new EventSlotForm());
        model.addAttribute("types", Arrays.asList(EventType.values()));
        return "admin/slot_form";
    }

    // CREATE (POST)
    @PostMapping("/slots")
    public String create(@Valid @ModelAttribute("form") EventSlotForm form,
                         BindingResult br,
                         Model model) {

        if (br.hasErrors()) {
            model.addAttribute("types", Arrays.asList(EventType.values()));
            return "admin/slot_form";
        }

        if (form.getStartTime() == null || form.getEndTime() == null) {
            model.addAttribute("types", Arrays.asList(EventType.values()));
            model.addAttribute("error", "Start time and end time are required.");
            return "admin/slot_form";
        }
        if (!form.getEndTime().isAfter(form.getStartTime())) {
            model.addAttribute("types", Arrays.asList(EventType.values()));
            model.addAttribute("error", "End time must be after start time.");
            return "admin/slot_form";
        }
        if ( form.getCapacity() < 1) {
            model.addAttribute("types", Arrays.asList(EventType.values()));
            model.addAttribute("error", "Capacity must be at least 1.");
            return "admin/slot_form";
        }

        EventSlot slot = new EventSlot();
        slot.setType(form.getType());
        slot.setStartTime(form.getStartTime());
        slot.setEndTime(form.getEndTime());
        slot.setCapacity(form.getCapacity());

        slotRepo.save(slot);
        return "redirect:/admin/slots?created";
    }

    // EDIT (GET)
    @GetMapping("/slots/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        EventSlot slot = slotRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found: " + id));

        EventSlotForm form = new EventSlotForm();
        form.setType(slot.getType());
        form.setStartTime(slot.getStartTime());
        form.setEndTime(slot.getEndTime());
        form.setCapacity(slot.getCapacity());

        model.addAttribute("slotId", id);
        model.addAttribute("form", form);
        model.addAttribute("types", Arrays.asList(EventType.values()));
        return "admin/slot_edit";
    }

    // EDIT (POST)
    @PostMapping("/slots/{id}/edit")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("form") EventSlotForm form,
                       BindingResult br,
                       Model model) {

        if (br.hasErrors()) {
            model.addAttribute("slotId", id);
            model.addAttribute("types", Arrays.asList(EventType.values()));
            return "admin/slot_edit";
        }

        EventSlot slot = slotRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found: " + id));

        if (form.getStartTime() == null || form.getEndTime() == null) {
            model.addAttribute("slotId", id);
            model.addAttribute("types", Arrays.asList(EventType.values()));
            model.addAttribute("error", "Start time and end time are required.");
            return "admin/slot_edit";
        }
        if (!form.getEndTime().isAfter(form.getStartTime())) {
            model.addAttribute("slotId", id);
            model.addAttribute("types", Arrays.asList(EventType.values()));
            model.addAttribute("error", "End time must be after start time.");
            return "admin/slot_edit";
        }
        if ( form.getCapacity() < 1) {
            model.addAttribute("slotId", id);
            model.addAttribute("types", Arrays.asList(EventType.values()));
            model.addAttribute("error", "Capacity must be at least 1.");
            return "admin/slot_edit";
        }

        slot.setType(form.getType());
        slot.setStartTime(form.getStartTime());
        slot.setEndTime(form.getEndTime());
        slot.setCapacity(form.getCapacity());

        slotRepo.save(slot);
        return "redirect:/admin/slots?updated";
    }

    // DELETE CONFIRM (GET)
    @GetMapping("/slots/{id}/delete")
    public String deleteConfirm(@PathVariable Long id, Model model) {
        model.addAttribute("id", id);
        return "admin/slot_delete_confirm";
    }

    // DELETE (POST)
    @PostMapping("/slots/{id}/delete")
    public String delete(@PathVariable Long id) {
        registrationRepo.deleteAllForSlot(id);
        slotRepo.deleteById(id);
        return "redirect:/admin/slots?deleted";
    }
}
