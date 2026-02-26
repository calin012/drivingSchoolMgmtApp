/** Clasa pentru accesarea entitatii User din baza de date (operatii CRUD si cautari).
 * @author Constantin Calin
 * @version 09.01.2026
 */


package ro.awj.drivingschool.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.awj.drivingschool.model.User;

import java.util.Optional;

public interface UserRepo extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
}
