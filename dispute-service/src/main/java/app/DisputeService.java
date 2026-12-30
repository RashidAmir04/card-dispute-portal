package app;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import app.Dispute.Status;
@Service
public class DisputeService {
  private final DisputeRepository repo;
  private final TriageClient triage;
  private final SalesforceClient salesforce;
  public DisputeService(DisputeRepository repo, TriageClient triage, SalesforceClient salesforce) {
    this.repo = repo; this.triage = triage; this.salesforce = salesforce;
  }

  public Dispute create(String owner, String merchant, BigDecimal amount, String reason) {
    var d = new Dispute();
    d.owner = owner; d.merchant = merchant; d.amount = amount; d.reason = reason;
    var t = triage.triage(reason);
    d.category = t.category(); d.priority = t.priority();
    var saved = repo.save(d);
    if ("HIGH".equals(saved.priority)) salesforce.createCase(saved);
    return saved;
  }
  public List<Dispute> list(String user, boolean agent) {
    return agent ? repo.findAll() : repo.findByOwner(user);
  }
  @Transactional
  public Dispute move(Long id, Status next) {
    var d = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    boolean ok = (d.status == Status.OPEN && next == Status.IN_REVIEW)
        || (d.status == Status.IN_REVIEW && (next == Status.RESOLVED || next == Status.REJECTED));
    if (!ok) throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid status change");
    d.status = next;
    return d;
  }
}
