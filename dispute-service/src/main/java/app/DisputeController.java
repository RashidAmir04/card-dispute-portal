package app;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class DisputeController {
  record NewDispute(@NotBlank String merchant, @NotNull @Positive BigDecimal amount, @NotBlank @Size(max = 1000) String reason) {}
  private final DisputeService service;
  DisputeController(DisputeService service) { this.service = service; }

  private boolean agent(Authentication a) {
    return a.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_AGENT"));
  }
  @GetMapping("/me") Map<String, Object> me(Authentication a) { return Map.of("name", a.getName(), "agent", agent(a)); }
  @GetMapping("/disputes") List<Dispute> list(Authentication a) { return service.list(a.getName(), agent(a)); }
  @PostMapping("/disputes") Dispute create(@Valid @RequestBody NewDispute n, Authentication a) {
    return service.create(a.getName(), n.merchant(), n.amount(), n.reason());
  }
  @PatchMapping("/disputes/{id}/{status}") Dispute move(@PathVariable Long id, @PathVariable Dispute.Status status) {
    return service.move(id, status);
  }
}
