/** Clasa pentru accesarea entitatii EventRegistration din baza de date (CRUD, verificari si stergeri).
 * @author Constantin Calin
 * @version 10.01.2026
 */


package ro.awj.drivingschool.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.awj.drivingschool.model.EventRegistration;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.query.Param;

public interface EventRegistrationRepo extends JpaRepository<EventRegistration, Long> {

    List<EventRegistration> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    @Transactional
    @Modifying
    @Query("delete from EventRegistration r where r.slot.id = :slotId")
    void deleteAllForSlot(@Param("slotId") Long slotId);

    @Transactional
    @Modifying
    @Query("delete from EventRegistration r where r.student.id = :studentId")
    void deleteAllByStudentId(Long studentId);


    long countBySlotIdAndCanceledFalse(Long slotId);

    Optional<EventRegistration> findByStudentIdAndSlotId(Long studentId, Long slotId);

    boolean existsByStudentIdAndSlotIdAndCanceledFalse(Long studentId, Long slotId);

    List<EventRegistration> findByStudentIdAndCanceledFalse(Long studentId);
}
