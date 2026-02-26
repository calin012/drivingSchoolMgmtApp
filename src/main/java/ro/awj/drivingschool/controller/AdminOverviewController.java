
/** Clasa pentru pagina principala a administratorului si acces rapid la sectiunile de administrare.
 * @author Constantin Calin
 * @version 12.01.2026
 */


package ro.awj.drivingschool.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ro.awj.drivingschool.service.AdminService;

@Controller
@RequestMapping("/admin")
public class AdminOverviewController {

    private final AdminService adminService;

    public AdminOverviewController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public String adminHome() {
        return "admin/home";
    }

    @GetMapping("/students")
    public String students(Model model) {
        model.addAttribute("students", adminService.allStudents());
        return "admin/students_list";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", adminService.allUsers());
        return "admin/users_list";
    }

    @GetMapping("/registrations")
    public String registrations(Model model) {
        model.addAttribute("regs", adminService.allRegistrations());
        return "admin/registrations_list";
    }

    // confirm student delete
    @GetMapping("/students/{id}/delete")
    public String deleteStudentConfirm(@PathVariable Long id, Model model) {
        model.addAttribute("studentId", id);
        return "admin/student_delete_confirm";
    }

    @PostMapping("/students/{id}/delete")
    public String deleteStudent(@PathVariable Long id) {
        adminService.deleteStudent(id);
        return "redirect:/admin/students?deleted";
    }

    // cancel any registration
    @PostMapping("/registrations/{id}/cancel")
    public String cancelRegistration(@PathVariable Long id) {
        adminService.cancelRegistration(id);
        return "redirect:/admin/registrations?canceled";
    }
}
