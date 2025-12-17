package PublicTransport.repositories;

import PublicTransport.entities.TrafficAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrafficAlertRepository extends JpaRepository<TrafficAlert, Long> {
    List<TrafficAlert> findByLineIdAndIsActiveTrue(Long lineId);
    List<TrafficAlert> findByIsActiveTrue();
}
