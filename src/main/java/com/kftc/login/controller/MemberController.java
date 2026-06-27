package com.kftc.login.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.kftc.login.dto.GauthUser;

@Controller
public class MemberController {

    @GetMapping("/member/info.do")
    public String memberInfo(
            HttpServletRequest request,
            Model model
    ) {

        HttpSession session =
            request.getSession(false);

        if (session == null) {
            return "redirect:/index.do";
        }

        GauthUser loginUser =
            (GauthUser) session.getAttribute(
                "loginUser"
            );

        if (loginUser == null) {
            return "redirect:/index.do";
        }

        model.addAttribute(
            "loginUser",
            loginUser
        );

        model.addAttribute(
            "sessionId",
            session.getId()
        );

        model.addAttribute(
            "sessionCreatedAt",
            new Date(
                session.getCreationTime()
            )
        );

        model.addAttribute(
            "sessionLastAccessedAt",
            new Date(
                session.getLastAccessedTime()
            )
        );

        model.addAttribute(
            "sessionMaxInactiveInterval",
            session.getMaxInactiveInterval()
        );

        List<String> cookieList =
            new ArrayList<>();

        Cookie[] cookies =
            request.getCookies();

        if (cookies != null) {

            for (Cookie cookie : cookies) {

                cookieList.add(
                    cookie.getName()
                    + " = "
                    + cookie.getValue()
                );
            }
        }

        model.addAttribute(
            "cookieList",
            cookieList
        );

        return "member-info";
    }
}