package com.polishpro.backend.controller;

import com.polishpro.backend.dto.ServiceCategoryResponse;
import com.polishpro.backend.dto.ServiceItemResponse;
import com.polishpro.backend.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceController {

    private final CatalogService catalogService;

    @GetMapping
    public List<ServiceCategoryResponse> categories() {
        return catalogService.getCategories();
    }

    @GetMapping("/{code}/items")
    public List<ServiceItemResponse> items(@PathVariable String code) {
        return catalogService.getItems(code);
    }
}