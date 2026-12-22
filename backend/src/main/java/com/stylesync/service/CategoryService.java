package com.stylesync.service;

import com.stylesync.dto.category.CategoryDto;
import com.stylesync.dto.category.CategoryRequest;
import com.stylesync.entity.Category;
import com.stylesync.exception.ConflictException;
import com.stylesync.exception.ResourceNotFoundException;
import com.stylesync.repository.CategoryRepository;
import com.stylesync.repository.WardrobeItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final WardrobeItemRepository wardrobeItemRepository;

    public CategoryService(CategoryRepository categoryRepository, WardrobeItemRepository wardrobeItemRepository) {
        this.categoryRepository = categoryRepository;
        this.wardrobeItemRepository = wardrobeItemRepository;
    }

    public List<CategoryDto> listActiveCategories() {
        return categoryRepository.findByStatusOrderByNameAsc("Active").stream()
                .map(c -> CategoryDto.fromEntity(c, wardrobeItemRepository.countByCategoryId(c.getId())))
                .toList();
    }

    public List<CategoryDto> listAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(c -> CategoryDto.fromEntity(c, wardrobeItemRepository.countByCategoryId(c.getId())))
                .toList();
    }

    public CategoryDto getCategory(Long id) {
        Category c = getEntity(id);
        return CategoryDto.fromEntity(c, wardrobeItemRepository.countByCategoryId(c.getId()));
    }

    public Category getEntity(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    @Transactional
    public CategoryDto createCategory(CategoryRequest req) {
        String name = req.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category '" + name + "' already exists.");
        }
        Category c = new Category();
        c.setName(name);
        c.setDescription(req.getDescription());
        c.setIcon(req.getIcon() != null ? req.getIcon() : "bi-tag");
        c.setColorHex(req.getColorHex() != null ? req.getColorHex() : "#141210");
        c.setStatus(req.getStatus() != null ? req.getStatus() : "Active");
        Category saved = categoryRepository.save(c);
        return CategoryDto.fromEntity(saved, 0);
    }

    @Transactional
    public CategoryDto updateCategory(Long id, CategoryRequest req) {
        Category c = getEntity(id);
        String newName = req.getName().trim();
        if (!c.getName().equalsIgnoreCase(newName) && categoryRepository.existsByNameIgnoreCase(newName)) {
            throw new ConflictException("Category '" + newName + "' already exists.");
        }
        c.setName(newName);
        if (req.getDescription() != null) c.setDescription(req.getDescription());
        if (req.getIcon() != null) c.setIcon(req.getIcon());
        if (req.getColorHex() != null) c.setColorHex(req.getColorHex());
        if (req.getStatus() != null) c.setStatus(req.getStatus());
        Category saved = categoryRepository.save(c);
        return CategoryDto.fromEntity(saved, wardrobeItemRepository.countByCategoryId(saved.getId()));
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category c = getEntity(id);
        long count = wardrobeItemRepository.countByCategoryId(id);
        if (count > 0) {
            throw new ConflictException("Cannot delete category '" + c.getName() + "' because " + count + " wardrobe item(s) belong to it.");
        }
        categoryRepository.delete(c);
    }
}
