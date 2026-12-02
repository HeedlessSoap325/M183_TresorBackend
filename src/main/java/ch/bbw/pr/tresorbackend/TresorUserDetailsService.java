package ch.bbw.pr.tresorbackend;

import ch.bbw.pr.tresorbackend.exception.ApplicationError;
import ch.bbw.pr.tresorbackend.model.user.User;
import ch.bbw.pr.tresorbackend.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class TresorUserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {
    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user;
        try {
             user = userService.findByEmail(email);
        } catch (ApplicationError e) {
            throw new UsernameNotFoundException(e.getMessage());
        }

        List<String> roles = user.getAuthorities().stream().map((a) -> "ROLE_" + a.getValue()).toList();

        return org.springframework.security.core.userdetails.User.builder()
            .username(email)
            .password(user.getPassword())
            .authorities(roles.toArray(new String[0]))
            .build();
    }
}
