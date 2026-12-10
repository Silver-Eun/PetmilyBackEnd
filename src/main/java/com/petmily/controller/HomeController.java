package com.petmily.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    @GetMapping(value = "/api/home")
    public String home(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        if (session.getAttribute("loginID") == null) {
            request.changeSessionId();
            session.setAttribute("loginID", "admin");
            session.setAttribute("loginName", "Portfolio Demo");
            session.setAttribute("portfolioDemo", Boolean.TRUE);
        }

        return "home";
    }
}
