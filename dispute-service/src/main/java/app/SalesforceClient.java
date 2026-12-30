package app;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import com.fasterxml.jackson.databind.JsonNode;
@Component
public class SalesforceClient {
  private final String domain, id, secret;
  public SalesforceClient(@Value("${salesforce.domain}") String domain,
      @Value("${salesforce.client-id}") String id, @Value("${salesforce.client-secret}") String secret) {
    this.domain = domain; this.id = id; this.secret = secret;
  }
  public void createCase(Dispute d) {
    if (domain.isBlank()) return; // sync is off until configured
    try {
      var http = RestClient.create("https://" + domain);
      var form = new LinkedMultiValueMap<String, String>();
      form.add("grant_type", "client_credentials");
      form.add("client_id", id);
      form.add("client_secret", secret);
      var token = http.post().uri("/services/oauth2/token")
          .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form)
          .retrieve().body(JsonNode.class).get("access_token").asText();
      http.post().uri("/services/data/v61.0/sobjects/Case")
          .header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON)
          .body(Map.of("Subject", "Card dispute #" + d.id, "Description", d.reason,
              "Priority", "High", "Origin", "Web"))
          .retrieve().toBodilessEntity();
    } catch (Exception e) {
      LoggerFactory.getLogger(getClass()).warn("Salesforce sync failed for dispute {}", d.id, e);
    }
  }
}
