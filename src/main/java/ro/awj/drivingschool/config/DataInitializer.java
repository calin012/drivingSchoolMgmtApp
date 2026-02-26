
/** Clasa pentru initializarea datelor de baza la pornirea aplicatiei (ex: admin implicit).
 * @author Constantin Calin
 * @version 04.01.2026
 */

package ro.awj.drivingschool.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import ro.awj.drivingschool.model.Role;
import ro.awj.drivingschool.model.User;
import ro.awj.drivingschool.repo.UserRepo;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initAdmin(UserRepo userRepo, PasswordEncoder encoder) {
        return args -> {
            if (userRepo.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                admin.setEnabled(true);
                userRepo.save(admin);
            }
        };
    }
}
