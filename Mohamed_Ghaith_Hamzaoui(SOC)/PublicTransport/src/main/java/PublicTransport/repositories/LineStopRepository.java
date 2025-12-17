package PublicTransport.repositories;

import PublicTransport.entities.LineStop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LineStopRepository extends JpaRepository<LineStop, Long> {
    List<LineStop> findByStopId(Long stopId);
}
