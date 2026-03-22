package com.dat.ecommerce.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class HomeController {

    @GetMapping("/")
    public RedirectView home() {
        // Chuyển hướng tới swagger-ui để dễ kiểm tra tài liệu API
        return new RedirectView("/swagger-ui/index.html");
    }

    @GetMapping("/error")
    public RedirectView error() {
        // Tùy chọn: chuyển hướng /error về tài liệu API, hoặc trả trang lỗi cụ thể
        return new RedirectView("/swagger-ui/index.html");
    }
}
