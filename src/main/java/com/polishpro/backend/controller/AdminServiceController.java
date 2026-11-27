package com.polishpro.backend.controller;

import com.polishpro.backend.dto.*;
import com.polishpro.backend.service.CatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminServiceController {

    private final CatalogService catalogService;

    @PostMapping(value = "/categories/{code}/items",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ServiceItemResponse> createItem(@PathVariable String code,
                                                          @RequestParam("name") String name,
                                                          @RequestParam("price") Integer price,
                                                          @RequestParam("image") MultipartFile image) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(catalogService.createItem(code, name, price, image));
    }

    @PutMapping("/categories/{id}")
    public ServiceCategoryResponse updateCategory(@PathVariable Long id,
                                                  @Valid @RequestBody ServiceCategoryUpdateRequest req) {
        return catalogService.updateCategory(id, req);
    }

    @PutMapping("/items/{id}")
    public ServiceItemResponse updateItem(@PathVariable Long id,
                                          @Valid @RequestBody ServiceItemUpdateRequest req) {
        return catalogService.updateItem(id, req);
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        catalogService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}