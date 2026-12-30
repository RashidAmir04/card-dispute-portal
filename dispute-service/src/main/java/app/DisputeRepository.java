package app;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DisputeRepository extends JpaRepository<Dispute, Long> {
  List<Dispute> findByOwner(String owner);
}
