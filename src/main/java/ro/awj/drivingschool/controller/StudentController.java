/** Clasa pentru functionalitatile studentului (dashboard, profil, editare, stergere cont).
 * @author Constantin Calin
 * @version 05.01.2026
 */



package ro.awj.drivingschool.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ro.awj.drivingschool.dto.StudentProfileForm;
import ro.awj.drivingschool.model.Student;
import ro.awj.drivingschool.service.StudentService;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public String studentHome() {
        return "student/home";
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        Student s = studentService.getByUsername(auth.getName());
        model.addAttribute("student", s);
        return "student/profile";
    }

    @GetMapping("/profile/edit")
    public String editProfileForm(Authentication auth, Model model) {
        Student s = studentService.getByUsername(auth.getName());

        StudentProfileForm form = new StudentProfileForm();
        form.setName(s.getName());
        form.setSurname(s.getSurname());
        form.setCnp(s.getCnp());
        form.setLicenseCategory(s.getLicenseCategory());

        model.addAttribute("form", form);
        return "student/profile_edit";
    }

    @PostMapping("/profile/edit")
    public String editProfile(Authentication auth,
                              @Valid @ModelAttribute("form") StudentProfileForm form,
                              BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "student/profile_edit";
        }

        studentService.updateProfile(auth.getName(), form);
        return "redirect:/student/profile?updated";
    }

    // Confirm delete page
    @GetMapping("/delete")
    public String deleteConfirm() {
        return "student/delete_confirm";
    }

    // Actually delete
    @PostMapping("/delete")
    public String deleteAccount(Authentication auth) {
        studentService.deleteAccount(auth.getName());
        return "redirect:/login?deleted";
    }
}
