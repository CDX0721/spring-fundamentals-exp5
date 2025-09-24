package cn.edu.xmu.javaee.productthymleaf.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    /**
     * 首页，重定向到商品列表
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/products";
    }
}
