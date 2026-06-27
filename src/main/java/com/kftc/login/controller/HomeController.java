package com.kftc.login.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/index.do")
    public String index(Model model) {

        model.addAttribute(
            "message",
            "네이버 로그인 연동 준비 완료"
        );

        return "index";
    }
}