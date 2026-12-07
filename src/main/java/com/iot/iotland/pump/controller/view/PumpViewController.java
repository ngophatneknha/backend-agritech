package com.iot.iotland.pump.controller.view;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/pumps")
public class PumpViewController {

    @GetMapping()
    public String homePage(Model model) {
        // Lấy Authentication từ SecurityContext (do JwtAuthFilter set vào)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        String username = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            username = userDetails.getUsername();
        }

        // Truyền userName (nếu cần show ở header/menu)
        model.addAttribute("username", username);

        // View chính, phần data sẽ để JS (axios) gọi API riêng
        model.addAttribute("content", "pages/pump :: content");
        model.addAttribute("pageTitle", "Quản Lý Máy Bơm");
        return "pages/pump";
    }

}
