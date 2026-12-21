package com.stagelink.api.backoffice.controller;

import com.stagelink.api.backoffice.dto.BannerDTO;
import com.stagelink.api.backoffice.service.BannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class BannerRestController {

    private final BannerService service;

    @GetMapping("/api/banners")
    public List<BannerDTO> selectBannerList() {
        return service.selectBannerList(null);
    }

    @GetMapping("/api/admin/banners")
    public List<BannerDTO> manageBannerList(Principal principal) {
        return service.selectBannerList(principal.getName());
    }

    @RequestMapping(path = {"/api/admin/banners", "/api/admin/banners/{id}"}, method = RequestMethod.POST)
    public BannerDTO saveBanner(@PathVariable(required = false) Long id, @RequestPart("data") BannerDTO dto,
                         @RequestPart(value = "file", required = false) MultipartFile file, Principal principal) {
        return service.saveBanner(id, dto, principal.getName(), file);
    }

    @DeleteMapping("/api/admin/banners/{id}")
    public void archiveBanner(@PathVariable Long id, Principal principal) {
        service.archiveBanner(id, principal.getName());
    }
}
