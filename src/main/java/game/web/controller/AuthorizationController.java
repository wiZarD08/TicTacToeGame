package game.web.controller;

import game.domain.model.User;
import game.domain.service.UserService;
import game.security.AuthorizationService;
import game.security.Constants;
import game.security.JwtProvider;
import game.security.JwtUtil;
import game.security.model.JwtRequest;
import game.security.model.JwtResponse;
import game.web.model.SignUpRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Controller
public class AuthorizationController {
    @Autowired
    private UserService userService;
    @Autowired
    private AuthorizationService authorizationService;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/signUp")
    public String registration(Model model) {
        model.addAttribute(new SignUpRequest());
        return "signUp";
    }

    @PostMapping("/signUp")
    public String postRegistrationParams(@ModelAttribute SignUpRequest signUpRequest) {
        if (!userService.registerUser(signUpRequest)) {
            return "redirect:/signUp?error";
        }
        return "redirect:/game";
    }

    @GetMapping("/login")
    public String getLoginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String authenticate(Model model, HttpServletRequest request, HttpServletResponse response) {
        boolean error = false;
        String login = request.getParameter("username");
        String password = request.getParameter("password");

        if (login != null && password != null) {
            JwtResponse jwtResponse = authorizationService.authorize(new JwtRequest(login, password));
            if (jwtResponse == null) {
                error = true;
            } else {
                response.addCookie(authorizationService.createCookie(Constants.ACCESS_TOKEN, jwtResponse.getAccessToken()));
                response.addCookie(authorizationService.createCookie(Constants.REFRESH_TOKEN, jwtResponse.getRefreshToken()));
                SecurityContextHolder.getContext().setAuthentication(
                        jwtUtil.createAuthentication(jwtProvider.getClaims(jwtResponse.getAccessToken())));
            }
        } else error = true;
        if (error) {
            model.addAttribute("error", true);
            return "redirect:/login";
        }
        return "redirect:/game";
    }

    @ResponseBody
    @GetMapping("/access_token")
    public String updateAccessToken(HttpServletRequest request) {
        JwtResponse jwtResponse = authorizationService.getTokens(request);
        if (!authorizationService.refreshAccessToken(jwtResponse))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token has probably expired");
        return jwtResponse.getAccessToken();
    }

    @ResponseBody
    @GetMapping("/refresh_token")
    public String updateRefreshToken(HttpServletRequest request) {
        JwtResponse jwtResponse = authorizationService.getTokens(request);
        if (!authorizationService.refreshRefreshToken(jwtResponse))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token has probably expired");
        return jwtResponse.getRefreshToken();
    }

    @Data
    @AllArgsConstructor
    public static class UserInfo {
        private UUID uuid;
        private String login;
    }

    @ResponseBody
    @GetMapping("/access_token/user")
    public UserInfo getUserFromAccessToken(HttpServletRequest request) {
        UUID userUuid = authorizationService.getUserIdFromRequestCookie(request);
        if (userUuid != null) {
            User user = userService.getUserByUuid(userUuid);
            if (user != null) {
                return new UserInfo(user.getUuid(), user.getLogin());
            }
        }
        return null;
    }
}
