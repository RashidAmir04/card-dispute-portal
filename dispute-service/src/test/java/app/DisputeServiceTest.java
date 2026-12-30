package app;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
class DisputeServiceTest {
  DisputeRepository repo = mock(DisputeRepository.class);
  DisputeService service = new DisputeService(repo, mock(TriageClient.class), mock(SalesforceClient.class));

  @Test void openCannotJumpToResolved() {
    when(repo.findById(1L)).thenReturn(Optional.of(new Dispute()));
    assertThrows(ResponseStatusException.class, () -> service.move(1L, Dispute.Status.RESOLVED));
  }
  @Test void openMovesToReview() {
    when(repo.findById(1L)).thenReturn(Optional.of(new Dispute()));
    assertEquals(Dispute.Status.IN_REVIEW, service.move(1L, Dispute.Status.IN_REVIEW).status);
  }
}
