package game.security;

import game.domain.model.User;
import game.domain.service.UserService;
import game.security.model.JwtRequest;
import game.security.model.JwtResponse;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.UUID;

@Service
public class AuthorizationService {
    private final UserService userService;
    private final JwtProvider jwtProvider;

    @Autowired
    public AuthorizationService(UserService userService, JwtProvider jwtProvider) {
        this.userService = userService;
        this.jwtProvider = jwtProvider;
    }

    public JwtResponse authorize(JwtRequest jwtRequest) {
        User user = userService.authorizeUser(jwtRequest.getLogin());
        if (user == null) return null;
        if (!userService.getEncoder().matches(jwtRequest.getPassword(), user.getPassword()))
            return null;
        return new JwtResponse(jwtProvider.generateAccessToken(user), jwtProvider.generateRefreshToken(user));
    }

    // Use refresh token to generate new access token
    public boolean refreshAccessToken(JwtResponse jwtResponse) {
        Claims jwtClaims = jwtProvider.getClaims(jwtResponse.getRefreshToken());
        if (jwtClaims != null) {
            User user = userService.getUserByUuid(UUID.fromString(jwtClaims.getSubject()));
            if (user != null) {
                jwtResponse.setAccessToken(jwtProvider.generateAccessToken(user));
                return true;
            }
        }
        return false;
    }

    // Use refresh token to generate new refresh token and disable the old one
    public boolean refreshRefreshToken(JwtResponse jwtResponse) {
        Claims jwtClaims = jwtProvider.getClaims(jwtResponse.getRefreshToken());
        if (jwtClaims != null) {
            User user = userService.getUserByUuid(UUID.fromString(jwtClaims.getSubject()));
            if (user != null) {
                jwtProvider.addNotValidRefreshToken(jwtResponse.getRefreshToken());
                jwtResponse.setRefreshToken(jwtProvider.generateRefreshToken(user));
                return true;
            }
        }
        return false;
    }

    public Cookie createCookie(String name, String value) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        return cookie;
    }

    public String getToken(Cookie[] cookies, String name) {
        if (cookies == null) return null;
        return Arrays.stream(cookies)
                .filter(c -> c.getName().equals(name))
                .findFirst()
                .map(Cookie::getValue)
                .orElse(null);
    }

    /*
    Check if cookie with name COOKIE_VERSION is ok,
    to avoid getting cookies from previous program runs
    Param cookieUuid is the uuid of current program run
    Return tokens from request
     */
    public JwtResponse getTokensAndCheckVersion(HttpServletRequest request, HttpServletResponse response, UUID cookieUuid) {
        Cookie[] cookies = request.getCookies();
        JwtResponse jwtResponse = new JwtResponse();
        String version = getToken(cookies, Constants.COOKIE_VERSION);
        if (version == null) {
            response.addCookie(createCookie(Constants.COOKIE_VERSION, cookieUuid.toString()));
            response.addCookie(createCookie(Constants.ACCESS_TOKEN, ""));
            response.addCookie(createCookie(Constants.REFRESH_TOKEN, ""));
        } else if (!version.equals(cookieUuid.toString())) {
            response.addCookie(createCookie(Constants.COOKIE_VERSION, cookieUuid.toString()));
            response.addCookie(createCookie(Constants.ACCESS_TOKEN, ""));
            response.addCookie(createCookie(Constants.REFRESH_TOKEN, ""));
        } else {
            jwtResponse.setAccessToken(getToken(cookies, Constants.ACCESS_TOKEN));
            jwtResponse.setRefreshToken(getToken(cookies, Constants.REFRESH_TOKEN));
        }
        return jwtResponse;
    }

    public JwtResponse getTokens(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        JwtResponse jwtResponse = new JwtResponse();
        jwtResponse.setAccessToken(getToken(cookies, Constants.ACCESS_TOKEN));
        jwtResponse.setRefreshToken(getToken(cookies, Constants.REFRESH_TOKEN));
        return jwtResponse;
    }

    public UUID getUserIdFromRequestCookie(HttpServletRequest request) {
        String accessToken = getToken(request.getCookies(), Constants.ACCESS_TOKEN);
        Claims claims = jwtProvider.getClaims(accessToken);
        if (claims != null) {
            return UUID.fromString(claims.getSubject());
        } else {
            String refreshToken = getToken(request.getCookies(), Constants.REFRESH_TOKEN);
            Claims claims1 = jwtProvider.getClaims(refreshToken);
            if (claims1 != null) {
                return UUID.fromString(claims1.getSubject());
            }
        }
        return null;
    }
}
