package PublicTransport.repositories;

import PublicTransport.entities.TransportLine;
import PublicTransport.enums.TransportType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TransportLineRepository extends JpaRepository<TransportLine, Long> {
    Optional<TransportLine> findByCode(String code);
    List<TransportLine> findByType(TransportType type);

    @Query("SELECT tl FROM TransportLine tl JOIN tl.stops ls WHERE ls.stop.id = :stopId")
    List<TransportLine> findByStopsStopId(@Param("stopId") Integer stopId);
}
