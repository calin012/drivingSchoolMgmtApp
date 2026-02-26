/** Clasa pentru logica de business a administratorului (vizualizari, stergeri, operatii de administrare).
 * @author Constantin Calin
 * @version 11.01.2026
 */


package ro.awj.drivingschool.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.awj.drivingschool.model.EventRegistration;
import ro.awj.drivingschool.model.Student;
import ro.awj.drivingschool.model.User;
import ro.awj.drivingschool.repo.EventRegistrationRepo;
import ro.awj.drivingschool.repo.StudentRepo;
import ro.awj.drivingschool.repo.UserRepo;

import java.util.List;

@Service
public class AdminService {

    private final StudentRepo studentRepo;
    private final UserRepo userRepo;
    private final EventRegistrationRepo regRepo;

    public AdminService(StudentRepo studentRepo, UserRepo userRepo, EventRegistrationRepo regRepo) {
        this.studentRepo = studentRepo;
        this.userRepo = userRepo;
        this.regRepo = regRepo;
    }

    public List<Student> allStudents() {
        // if you added the method:
        return studentRepo.findAllByOrderBySurnameAscNameAsc();
        // otherwise: return studentRepo.findAll();
    }

    public List<User> allUsers() {
        return userRepo.findAll();
    }

    public List<EventRegistration> allRegistrations() {
        return regRepo.findAll();
    }

    @Transactional
    public void cancelRegistration(Long regId) {
        EventRegistration reg = regRepo.findById(regId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found"));
        reg.setCanceled(true);
    }

    @Transactional
    public void deleteStudent(Long studentId) {
        Student s = studentRepo.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        // IMPORTANT: delete registrations first (otherwise FK constraint can block deletion)
        List<EventRegistration> regs = regRepo.findAll().stream()
                .filter(r -> r.getStudent().getId().equals(studentId))
                .toList();
        regRepo.deleteAll(regs);

        // Student has cascade ALL + orphanRemoval to User, so user will also be removed
        studentRepo.delete(s);
    }
}
