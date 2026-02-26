package ro.awj.drivingschool.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.awj.drivingschool.dto.StudentProfileForm;
import ro.awj.drivingschool.model.Student;
import ro.awj.drivingschool.repo.StudentRepo;
import ro.awj.drivingschool.repo.EventRegistrationRepo;
import ro.awj.drivingschool.repo.UserRepo;

@Service
public class StudentService {

    private final StudentRepo studentRepo;
    private final EventRegistrationRepo eventRegistrationRepo;
    private final UserRepo userRepo;

    public StudentService(
            StudentRepo studentRepo,
            EventRegistrationRepo eventRegistrationRepo,
            UserRepo userRepo
    ) {
        this.studentRepo = studentRepo;
        this.eventRegistrationRepo = eventRegistrationRepo;
        this.userRepo = userRepo;
    }


    public Student getByUsername(String username) {
        return studentRepo.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
    }

    @Transactional
    public void updateProfile(String username, StudentProfileForm form) {
        Student s = getByUsername(username);
        s.setName(form.getName());
        s.setSurname(form.getSurname());
        s.setCnp(form.getCnp());
        s.setLicenseCategory(form.getLicenseCategory());
        // No need to call save; transactional + managed entity updates are persisted
    }

    @Transactional
    public void deleteAccount(String username) {

        Student student = studentRepo.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        Long studentId = student.getId();
        Long userId = student.getUser().getId();

        // 1. delete registrations
        eventRegistrationRepo.deleteAllByStudentId(studentId);

        // 2. delete student
        studentRepo.deleteById(studentId);

        // 3. delete user
        userRepo.deleteById(userId);
    }


}
