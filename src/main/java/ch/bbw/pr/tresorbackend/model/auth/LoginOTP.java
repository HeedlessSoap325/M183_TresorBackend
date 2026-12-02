package ch.bbw.pr.tresorbackend.model.auth;

import lombok.*;

/**
 * LoginUser
 *   DTO for simple login
 * @author Peter Rutschmann
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginOTP {
    public String otp;
}