package com.junesworld.projectboard.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {
    @GetMapping("/") // Home 버튼
    public String root() {
        return "forward:/articles";
    }
}
