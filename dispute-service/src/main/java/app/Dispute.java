package app;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
public class Dispute {
  public enum Status { OPEN, IN_REVIEW, RESOLVED, REJECTED }
  @Id @GeneratedValue public Long id;
  public String owner, merchant, category, priority;
  @Column(length = 1000) public String reason;
  public BigDecimal amount;
  @Enumerated(EnumType.STRING) public Status status = Status.OPEN;
  public Instant createdAt = Instant.now();
}
