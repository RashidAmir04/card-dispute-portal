package app;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
public class AuthController {
  record Login(String username, String password) {}
  private final AuthenticationManager auth;
  private final JwtEncoder encoder;
  AuthController(AuthenticationManager auth, JwtEncoder encoder) { this.auth = auth; this.encoder = encoder; }

  @PostMapping("/api/login")
  Map<String, String> login(@RequestBody Login l) {
    try {
      var user = auth.authenticate(new UsernamePasswordAuthenticationToken(l.username(), l.password()));
      var claims = JwtClaimsSet.builder().subject(user.getName())
          .claim("roles", user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
          .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(3600)).build();
      var header = JwsHeader.with(MacAlgorithm.HS256).build();
      return Map.of("token", encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue());
    } catch (AuthenticationException e) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }
  }
}
