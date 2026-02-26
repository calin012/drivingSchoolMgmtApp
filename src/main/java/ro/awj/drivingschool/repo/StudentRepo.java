/** Clasa pentru accesarea entitatii Student din baza de date (operatii CRUD si cautari).
 * @author Constantin Calin
 * @version 10.01.2026
 */


package ro.awj.drivingschool.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.awj.drivingschool.model.Student;

import java.util.List;
import java.util.Optional;

public interface StudentRepo extends JpaRepository<Student, Long> {
    Optional<Student> findByUserUsername(String username);
    boolean existsByCnp(String cnp);

    List<Student> findAllByOrderBySurnameAscNameAsc();
}
