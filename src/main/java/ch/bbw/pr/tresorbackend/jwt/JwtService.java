package ch.bbw.pr.tresorbackend.jwt;

public interface JwtService {
    public String generateToken(String email);

    public boolean validateToken(String token);

    public String extractEmail(String token);
}
