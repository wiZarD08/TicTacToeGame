package game.security;

import game.security.model.JwtResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;
import java.util.UUID;

public class AuthFilter extends GenericFilterBean {
    @Autowired
    private AuthorizationService authorizationService;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private JwtUtil jwtUtil;
    private final UUID cookieUuid = UUID.randomUUID();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        JwtResponse jwtResponse = authorizationService.getTokensAndCheckVersion(httpRequest, httpResponse, cookieUuid);
        String accessToken = jwtResponse.getAccessToken();
        String refreshToken = jwtResponse.getRefreshToken();

        boolean accessIsValid = accessToken != null && !accessToken.isEmpty() && jwtProvider.validateAccessToken(accessToken);
        boolean refreshIsValid = refreshToken != null && !refreshToken.isEmpty() && jwtProvider.validateRefreshToken(refreshToken);
        if (accessIsValid || refreshIsValid) {
            boolean ok = true;
            if (!accessIsValid) {
                ok = authorizationService.refreshAccessToken(jwtResponse) && authorizationService.refreshRefreshToken(jwtResponse);
                httpResponse.addCookie(authorizationService.createCookie(Constants.ACCESS_TOKEN, jwtResponse.getAccessToken()));
                httpResponse.addCookie(authorizationService.createCookie(Constants.REFRESH_TOKEN, jwtResponse.getRefreshToken()));
            }
            if (ok)
                SecurityContextHolder.getContext().setAuthentication(
                        jwtUtil.createAuthentication(jwtProvider.getClaims(jwtResponse.getAccessToken())));
        }

        chain.doFilter(request, response);
    }
}
