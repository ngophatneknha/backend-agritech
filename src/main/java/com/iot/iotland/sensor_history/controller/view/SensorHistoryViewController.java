package com.iot.iotland.sensor_history.controller.view;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/sensor-histories")
public class SensorHistoryViewController {

    @GetMapping()
    public String homePage(Model model) {
        // SECURITY: Lấy thông tin user đã đăng nhập
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        String username = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            username = userDetails.getUsername();
        }

        // MODEL: Set attributes cho template
        model.addAttribute("username", username);
        model.addAttribute("content", "pages/sensor-history :: content");
        model.addAttribute("pageTitle", "Quản lý lịch sử cảm biến");

        // TEMPLATE: Trả về trang sensor history CRUD
        return "pages/sensor-history";
    }
}