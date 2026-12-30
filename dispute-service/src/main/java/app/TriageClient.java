package app;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
@Component
public class TriageClient {
  public record Result(String category, String priority) {}
  private final RestClient http;
  public TriageClient(@Value("${triage.url}") String url) { http = RestClient.create(url); }
  public Result triage(String reason) {
    try {
      return http.post().uri("/triage").body(Map.of("reason", reason)).retrieve().body(Result.class);
    } catch (Exception e) {
      return new Result("UNSORTED", "MEDIUM"); // manual review if triage is down
    }
  }
}
