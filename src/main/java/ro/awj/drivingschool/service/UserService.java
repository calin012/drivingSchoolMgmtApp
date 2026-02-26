package ro.awj.drivingschool.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.awj.drivingschool.dto.RegisterStudentForm;
import ro.awj.drivingschool.model.Role;
import ro.awj.drivingschool.model.Student;
import ro.awj.drivingschool.model.User;
import ro.awj.drivingschool.repo.StudentRepo;
import ro.awj.drivingschool.repo.UserRepo;

@Service
public class UserService {

    private final UserRepo userRepo;
    private final StudentRepo studentRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepo userRepo, StudentRepo studentRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.studentRepo = studentRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerStudent(RegisterStudentForm form) {
        if (userRepo.existsByUsername(form.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (studentRepo.existsByCnp(form.getCnp())) {
            throw new IllegalArgumentException("CNP already exists");
        }

        User user = new User();
        user.setUsername(form.getUsername());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.STUDENT);
        user.setEnabled(true);

        Student student = new Student();
        student.setUser(user);
        student.setName(form.getName());
        student.setSurname(form.getSurname());
        student.setCnp(form.getCnp());
        student.setLicenseCategory(form.getLicenseCategory());

        // Because Student has cascade ALL to User, saving student will save user too.
        studentRepo.save(student);
    }
}
