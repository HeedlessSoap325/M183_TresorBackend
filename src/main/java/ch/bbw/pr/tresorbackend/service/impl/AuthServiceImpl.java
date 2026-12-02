package ch.bbw.pr.tresorbackend.service.impl;

import ch.bbw.pr.tresorbackend.exception.ApplicationError;
import ch.bbw.pr.tresorbackend.jwt.JwtService;
import ch.bbw.pr.tresorbackend.model.*;
import ch.bbw.pr.tresorbackend.model.auth.AuthResponse;
import ch.bbw.pr.tresorbackend.model.auth.RotationResult;
import ch.bbw.pr.tresorbackend.model.user.User;
import ch.bbw.pr.tresorbackend.service.AuthService;
import ch.bbw.pr.tresorbackend.service.RefreshTokenService;
import ch.bbw.pr.tresorbackend.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;


@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserService userService;
    private final ConfigProperties configProperties;

    @Override
    public AuthResponse login(String email, HttpServletResponse response) throws ApplicationError {
        User user = userService.findByEmail(email);

        String accessToken = jwtService.generateToken(user.getEmail());

        String refreshToken = refreshTokenService.createRefreshToken(user);
        addRefreshTokenCookie(response, refreshToken);

        return new AuthResponse(
            accessToken,
            "Bearer "
        );
    }

    @Override
    public AuthResponse refreshToken(String refreshToken, HttpServletResponse response) throws ApplicationError {
        if (refreshToken == null) {
            deleteRefreshTokenCookie(response);
            throw new ApplicationError(HttpStatus.BAD_REQUEST, "No refresh token was provided");
        }

        RotationResult result = refreshTokenService.validateAndRotate(refreshToken);
        String accessToken = jwtService.generateToken(result.getUser().getEmail());
        addRefreshTokenCookie(response, result.getRefreshToken());

        return new AuthResponse(
            accessToken,
            "Bearer "
        );
    }

    @Override
    public void logout(String refreshToken, HttpServletResponse response) throws ApplicationError {
        if (refreshToken != null) {
            refreshTokenService.revokeToken(refreshToken);
        }

        deleteRefreshTokenCookie(response);
    }

    private void addRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        ResponseCookie cookie = ResponseCookie
            .from("__Host-refresh", refreshToken)
            .httpOnly(true)
            .secure(true)
            .sameSite("None")
            .path("/")
            .maxAge(configProperties.getRefreshTokenExpiration())
            .build();

        response.addHeader(
            HttpHeaders.SET_COOKIE,
            cookie.toString()
        );
    }

    private void deleteRefreshTokenCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie
            .from("__Host-refresh", "")
            .httpOnly(true)
            .secure(true)
            .sameSite("None")
            .path("/")
            .maxAge(0)
            .build();

        response.addHeader(
            HttpHeaders.SET_COOKIE,
            cookie.toString()
        );
    }
}
