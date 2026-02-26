/** Clasa pentru accesarea entitatii EventSlot din baza de date (operatii CRUD si interogari).
 * @author Constantin Calin
 * @version 10.01.2026
 */


package ro.awj.drivingschool.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.awj.drivingschool.model.EventSlot;
import ro.awj.drivingschool.model.EventType;

import java.time.LocalDateTime;
import java.util.List;

public interface EventSlotRepo extends JpaRepository<EventSlot, Long> {

    List<EventSlot> findByTypeOrderByStartTimeAsc(EventType type);

    List<EventSlot> findByStartTimeAfterOrderByStartTimeAsc(LocalDateTime time);

    List<EventSlot> findByEndTimeBeforeOrderByStartTimeDesc(LocalDateTime time);
}
