package ch.bbw.pr.tresorbackend.service.impl;

import ch.bbw.pr.tresorbackend.TresorPasswordEncoder;
import ch.bbw.pr.tresorbackend.model.ConfigProperties;
import ch.bbw.pr.tresorbackend.service.PasswordEncryptService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * PasswordEncryptService
 *   used to hash password and verify match
 * @author Peter Rutschmann
 */
@Service
public class PasswordEncryptServiceImpl implements PasswordEncryptService {
    private final TresorPasswordEncoder tresorPasswordEncoder;

    public PasswordEncryptServiceImpl(ConfigProperties configProperties) {
        tresorPasswordEncoder = new TresorPasswordEncoder(configProperties);
    }

    @Override
    public String hashPassword(String password) {
        return tresorPasswordEncoder.encode(password);
    }

    @Override
    public boolean matchPassword(String password, String hashedPassword) {
        return tresorPasswordEncoder.matches(hashedPassword, password);
    }
}