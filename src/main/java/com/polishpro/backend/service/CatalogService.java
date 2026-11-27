package com.polishpro.backend.service;

import com.polishpro.backend.dto.*;
import com.polishpro.backend.entity.ServiceCategory;
import com.polishpro.backend.entity.ServiceItem;
import com.polishpro.backend.repository.ServiceCategoryRepository;
import com.polishpro.backend.repository.ServiceItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ServiceCategoryRepository categoryRepository;
    private final ServiceItemRepository itemRepository;
    private final FileStorageService fileStorageService;

    // ---------- Customer (read) ----------

    public List<ServiceCategoryResponse> getCategories() {
        return categoryRepository.findAllByOrderByIdAsc().stream()
                .map(this::toCategoryResponse)
                .toList();
    }

    public List<ServiceItemResponse> getItems(String code) {
        if (categoryRepository.findByCode(code).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found");
        }
        return itemRepository.findByCategoryCodeAndActiveTrueOrderByIdAsc(code).stream()
                .map(this::toItemResponse)
                .toList();
    }

    // ---------- Admin (create, edit, delete) ----------

    public ServiceItemResponse createItem(String code, String name, Integer price, MultipartFile image) {
        ServiceCategory category = categoryRepository.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found"));

        if (name == null || name.isBlank() || price == null || price < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid name or price");
        }

        String imageUrl = fileStorageService.save(image);

        ServiceItem item = ServiceItem.builder()
                .category(category)
                .name(name.trim())
                .price(price)
                .imageUrl(imageUrl)
                .active(true)                 // live straight away
                .build();

        return toItemResponse(itemRepository.save(item));
    }

    public ServiceCategoryResponse updateCategory(Long id, ServiceCategoryUpdateRequest req) {
        ServiceCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found"));

        category.setTitle(req.title().trim());
        category.setDescription(req.description());
        return toCategoryResponse(categoryRepository.save(category));
    }

    public ServiceItemResponse updateItem(Long id, ServiceItemUpdateRequest req) {
        ServiceItem item = findActiveItem(id);

        item.setName(req.name().trim());
        item.setPrice(req.price());
        return toItemResponse(itemRepository.save(item));
    }

    public void deleteItem(Long id) {
        ServiceItem item = findActiveItem(id);

        item.setActive(false);          // soft delete
        itemRepository.save(item);
    }

    // ---------- helpers ----------

    private ServiceItem findActiveItem(Long id) {
        return itemRepository.findById(id)
                .filter(ServiceItem::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
    }

    private ServiceCategoryResponse toCategoryResponse(ServiceCategory c) {
        return new ServiceCategoryResponse(
                c.getId(), c.getCode(), c.getTitle(), c.getDescription(), c.getImageKey());
    }

    private ServiceItemResponse toItemResponse(ServiceItem i) {
        return new ServiceItemResponse(
                i.getId(), i.getName(), i.getPrice(), i.getImageKey(), i.getImageUrl());
    }
}