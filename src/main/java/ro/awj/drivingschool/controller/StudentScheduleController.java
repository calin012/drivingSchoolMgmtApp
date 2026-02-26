/** Clasa pentru programarea studentului (vizualizare sloturi, aplicare, anulare, lista evenimente).
 * @author Constantin Calin
 * @version 05.01.2026
 */


package ro.awj.drivingschool.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ro.awj.drivingschool.model.EventRegistration;
import ro.awj.drivingschool.model.EventSlot;
import ro.awj.drivingschool.model.EventType;
import ro.awj.drivingschool.model.Student;
import ro.awj.drivingschool.service.EventSlotService;
import ro.awj.drivingschool.service.RegistrationService;
import ro.awj.drivingschool.service.StudentService;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/student/schedule")
public class StudentScheduleController {

    private final EventSlotService slotService;
    private final RegistrationService regService;
    private final StudentService studentService;

    public StudentScheduleController(EventSlotService slotService,
                                     RegistrationService regService,
                                     StudentService studentService) {
        this.slotService = slotService;
        this.regService = regService;
        this.studentService = studentService;
    }

    @GetMapping
    public String scheduleHome() {
        return "student/schedule_home";
    }

    @GetMapping("/practical")
    public String practical(Authentication auth, Model model) {
        Student st = studentService.getByUsername(auth.getName());
        List<EventSlot> slots = slotService.getUpcomingByType(EventType.PRACTICAL_LESSON);

        model.addAttribute("studentId", st.getId());
        model.addAttribute("slots", slots);
        model.addAttribute("regService", regService);
        model.addAttribute("title", "Practical Lessons");
        model.addAttribute("now", LocalDateTime.now());
        return "student/slots_available";
    }

    @GetMapping("/exam")
    public String exam(Authentication auth, Model model) {
        Student st = studentService.getByUsername(auth.getName());
        List<EventSlot> slots = slotService.getUpcomingByType(EventType.THEORETICAL_EXAM);

        model.addAttribute("studentId", st.getId());
        model.addAttribute("slots", slots);
        model.addAttribute("regService", regService);
        model.addAttribute("title", "Theoretical Exams");
        model.addAttribute("now", LocalDateTime.now());
        return "student/slots_available";
    }

    @PostMapping("/apply/{slotId}")
    public String apply(Authentication auth, @PathVariable Long slotId, Model model) {
        try {
            regService.apply(auth.getName(), slotId);
            return "redirect:/student/schedule/my?applied";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "student/apply_error";
        }
    }

    @GetMapping("/my")
    public String my(Authentication auth, Model model) {
        List<EventRegistration> regs = regService.myRegistrations(auth.getName());
        model.addAttribute("regs", regs);
        model.addAttribute("now", LocalDateTime.now());
        return "student/my_registrations";
    }

    @GetMapping("/cancel/{regId}")
    public String cancelConfirm(@PathVariable Long regId, Model model) {
        model.addAttribute("regId", regId);
        return "student/cancel_confirm";
    }

    @PostMapping("/cancel/{regId}")
    public String cancel(Authentication auth, @PathVariable Long regId) {
        regService.cancelMyRegistration(auth.getName(), regId);
        return "redirect:/student/schedule/my?canceled";
    }
}
