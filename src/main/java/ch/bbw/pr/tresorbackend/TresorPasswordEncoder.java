package ch.bbw.pr.tresorbackend;

import ch.bbw.pr.tresorbackend.model.ConfigProperties;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class TresorPasswordEncoder implements PasswordEncoder {
    private final ConfigProperties configProperties;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Override
    public String encode(CharSequence rawPassword) {
        return encoder.encode(rawPassword + configProperties.getPepper());
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return encoder.matches(
            rawPassword + configProperties.getPepper(),
            encodedPassword
        );
    }
}
