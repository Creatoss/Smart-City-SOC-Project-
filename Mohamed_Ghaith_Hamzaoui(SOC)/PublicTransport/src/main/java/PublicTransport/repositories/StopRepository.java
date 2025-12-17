package PublicTransport.repositories;

import PublicTransport.entities.Stop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StopRepository extends JpaRepository<Stop, Long> {
    Optional<Stop> findByCode(String code);
    List<Stop> findByNameContainingIgnoreCase(String name);
}
