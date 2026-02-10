package com.deryck.stockwise.ui;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UiHomeController {

    @GetMapping({"/", "/ui"})
    public String home() {
        return "ui/index";
    }
}
