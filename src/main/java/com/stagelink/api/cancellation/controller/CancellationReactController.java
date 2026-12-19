package com.stagelink.api.cancellation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CancellationReactController {

    @GetMapping({"/cancel", "/cancel/{id}", "/cancellations", "/cancellations/**"})
    public String view() {
        return "main/main_axiosreact";
    }
}
