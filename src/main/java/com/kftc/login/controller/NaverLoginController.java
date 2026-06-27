package com.kftc.login.controller;

import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.kftc.login.dto.NaverUser;
import com.kftc.login.service.NaverLoginService;

@Controller
public class NaverLoginController {

    private static final String NAVER_STATE =
        "NAVER_LOGIN_STATE";

    private final NaverLoginService naverLoginService;

    public NaverLoginController(
            NaverLoginService naverLoginService
    ) {
        this.naverLoginService = naverLoginService;
    }

    @GetMapping("/auth/naver/login.do")
    public String login(
            HttpServletRequest request
    ) {

        HttpSession session =
            request.getSession(true);

        String state =
            UUID.randomUUID().toString();

        session.setAttribute(
            NAVER_STATE,
            state
        );

        String authorizationUrl =
            naverLoginService
                .createAuthorizationUrl(state);

        return "redirect:" + authorizationUrl;
    }

    @GetMapping("/auth/naver/callback.do")
    public String callback(
            @RequestParam(required = false)
            String code,

            @RequestParam(required = false)
            String state,

            @RequestParam(required = false)
            String error,

            @RequestParam(
                name = "error_description",
                required = false
            )
            String errorDescription,

            HttpServletRequest request,
            Model model
    ) {

        try {
            if (error != null) {
                throw new IllegalStateException(
                    "네이버 인증 거부: "
                    + error
                    + " / "
                    + errorDescription
                );
            }

            HttpSession session =
                request.getSession(false);

            if (session == null) {
                throw new IllegalStateException(
                    "로그인 세션이 없습니다."
                );
            }

            String savedState =
                (String) session.getAttribute(
                    NAVER_STATE
                );

            session.removeAttribute(NAVER_STATE);

            if (savedState == null
                    || !savedState.equals(state)) {

                throw new IllegalStateException(
                    "state 값이 일치하지 않습니다."
                );
            }

            if (code == null || code.isBlank()) {
                throw new IllegalStateException(
                    "네이버 인증 코드가 없습니다."
                );
            }

            String accessToken =
                naverLoginService
                    .requestAccessToken(
                        code,
                        state
                    );

            NaverUser user =
                naverLoginService
                    .requestUserProfile(
                        accessToken
                    );

            session.setAttribute(
                "loginUser",
                user
            );

            model.addAttribute(
                "user",
                user
            );

            return "login-result";

        } catch (Exception e) {

            model.addAttribute(
                "errorMessage",
                e.getMessage()
            );

            return "login-error";
        }
    }

    @GetMapping("/auth/logout.do")
    public String logout(
            HttpServletRequest request
    ) {

        HttpSession session =
            request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return "redirect:/index.do";
    }
}