package com.sproject.service.impl;

import com.sproject.domain.UserRole;
import com.sproject.exceptions.UserException;
import com.sproject.mapper.CategoryMapper;
import com.sproject.modal.Category;
import com.sproject.modal.Store;
import com.sproject.modal.User;
import com.sproject.payload.dto.CategoryDTO;
import com.sproject.repository.CategoryRepository;
import com.sproject.repository.StoreRepository;
import com.sproject.service.CategoryService;
import com.sproject.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final UserService userService;
    private final StoreRepository storeRepository;

    @Override
    public CategoryDTO createCategory(CategoryDTO dto) throws Exception {
        User user = userService.getCurrentUser();

        Store store = storeRepository.findById(dto.getStoreId()).orElseThrow(
                () -> new Exception("Store not found")
        );

        Category category = Category.builder()
                .store(store)
                .name(dto.getName())
                .build();

        checkAuthority(user, category.getStore());

        return CategoryMapper.toDTO(categoryRepository.save(category));
    }

    @Override
    public List<CategoryDTO> getCategoriesByStore(Long storeId) {
        List<Category> categories = categoryRepository.findByStoreId(storeId);
        return categories.stream()
                .map(CategoryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryDTO updateCategory(Long id, CategoryDTO dto) throws Exception {
        Category category = categoryRepository.findById(id).orElseThrow(
                () -> new Exception("Category not found")
        );
        User user = userService.getCurrentUser();

        category.setName(dto.getName());
        checkAuthority(user, category.getStore());
        return CategoryMapper.toDTO(categoryRepository.save(category));
    }

    @Override
    public void deleteCategory(Long id) throws Exception {
        Category category = categoryRepository.findById(id).orElseThrow(
                () -> new Exception("Category not found")
        );
        User user = userService.getCurrentUser();

        checkAuthority(user, category.getStore());
        categoryRepository.delete(category);
    }

    private void checkAuthority(User user, Store store) throws Exception {
        boolean isAdmin = UserRole.ROLE_STORE_ADMIN.equals(user.getRole());
        boolean isManager = UserRole.ROLE_STORE_MANAGER.equals(user.getRole());

        Long storeAdminId = store.getStoreAdmin() != null ? store.getStoreAdmin().getId() : null;
        boolean isSameStore = user.getId().equals(storeAdminId);

        if (!(isAdmin && isSameStore) && !isManager) {
            throw new Exception("You don't have permission to manage this category");
        }
    }
}