package com.iot.iotland.sensor.controller.view;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequestMapping("/sensors")
public class SensorViewController {
    @GetMapping()
    public String homePage(Model model) {
        // lấy authentication từ security context
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // tạo username rỗng để set username từ auth vào
        String username = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            username = userDetails.getUsername();
        }

        model.addAttribute("username", username);
        model.addAttribute("content", "pages/sensor :: content");
        model.addAttribute("pageTitle", "Quản lý cảm biến");
        return "pages/sensor";
    }

    @GetMapping("/chart")
    public String chart(Model model) {
        model.addAttribute("content", "pages/sensor-history-chart :: content");
        model.addAttribute("pageTitle", "Biểu đồ lịch sử cảm biến");

        return "pages/sensor-history-chart";
    }
}   
