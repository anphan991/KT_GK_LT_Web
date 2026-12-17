package lt_web.service.impl;

import lt_web.entity.Category_24162004;
import lt_web.entity.User_24162004;
import lt_web.repository.CategoryRepository_24162004;
import lt_web.repository.TaskRepository_24162004;
import lt_web.service.CategoryService_24162004;
import lt_web.util.Constant_24162004;
import lt_web.util.ValidationUtil_24162004;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class CategoryServiceImpl_24162004 implements CategoryService_24162004 {

    private final CategoryRepository_24162004 categoryRepository;
    private final TaskRepository_24162004 taskRepository;

    public CategoryServiceImpl_24162004(CategoryRepository_24162004 categoryRepository,
                                        TaskRepository_24162004 taskRepository) {
        this.categoryRepository = categoryRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category_24162004> findAllVisibleForUser(Integer userId) {
        List<Category_24162004> list = categoryRepository.findAllVisibleForUser(userId);
        attachTaskCounts(userId, list);
        return list;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Category_24162004> findPaginatedForUser(Integer userId, String keyword, String flowType,
                                                        Boolean activeOnly, int page, int pageSize) {
        String cleanKw = ValidationUtil_24162004.trimToNull(keyword);
        String cleanFlow = ValidationUtil_24162004.trimToNull(flowType);
        Page<Category_24162004> result = categoryRepository.searchVisiblePaginated(
                userId, cleanKw, cleanFlow, activeOnly, PageRequest.of(Math.max(0, page - 1), pageSize));
        attachTaskCounts(userId, result.getContent());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Category_24162004> findByIdVisible(Integer categoryId, Integer userId) {
        if (categoryId == null) {
            return Optional.empty();
        }
        Optional<Category_24162004> opt = categoryRepository.findByCategoryId(categoryId);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        Category_24162004 cat = opt.get();
        if (cat.getUser() != null && !cat.getUser().getUserId().equals(userId)) {
            return Optional.empty();
        }
        attachTaskCounts(userId, List.of(cat));
        return Optional.of(cat);
    }

    @Override
    public Category_24162004 saveCategory(Integer categoryId,
                                          String categoryName,
                                          String categoryCode,
                                          String flowType,
                                          String monthlyQuotaRaw,
                                          String iconColor,
                                          String description,
                                          boolean active,
                                          User_24162004 owner) {
        String cleanName = ValidationUtil_24162004.trim(categoryName);
        if (ValidationUtil_24162004.isBlank(cleanName) || cleanName.length() > 120) {
            throw new IllegalArgumentException("Tên danh mục phải từ 1 đến 120 ký tự.");
        }

        String cleanCode = ValidationUtil_24162004.trimToNull(categoryCode);
        if (cleanCode == null) {
            cleanCode = "CAT-" + (System.currentTimeMillis() % 1000000L);
        } else {
            cleanCode = cleanCode.toUpperCase(Locale.ROOT);
            if (!ValidationUtil_24162004.isValidCode(cleanCode)) {
                throw new IllegalArgumentException("Mã danh mục chỉ gồm chữ, số, gạch ngang hoặc gạch dưới (2-60 ký tự).");
            }
        }

        String resolvedFlow = Constant_24162004.FLOW_INCOME.equalsIgnoreCase(ValidationUtil_24162004.trim(flowType))
                ? Constant_24162004.FLOW_INCOME
                : Constant_24162004.FLOW_EXPENSE;

        BigDecimal quota = ValidationUtil_24162004.isBlank(monthlyQuotaRaw)
                ? BigDecimal.ZERO
                : ValidationUtil_24162004.parseMoney(monthlyQuotaRaw, "Định mức ngân sách danh mục", true);

        String cleanColor = ValidationUtil_24162004.trimToNull(iconColor);
        if (cleanColor == null) {
            cleanColor = Constant_24162004.FLOW_INCOME.equals(resolvedFlow) ? "#15803d" : "#2358c4";
        }
        String cleanDesc = ValidationUtil_24162004.trim(description);
        if (cleanDesc != null && cleanDesc.length() > 300) {
            throw new IllegalArgumentException("Mô tả danh mục không quá 300 ký tự.");
        }

        boolean editMode = categoryId != null;
        Category_24162004 target;
        if (editMode) {
            target = findByIdVisible(categoryId, owner.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục cần cập nhật."));
        } else {
            target = new Category_24162004();
            target.setUser(owner);
        }

        Optional<Category_24162004> existingByCode = categoryRepository.findByCategoryCodeIgnoreCase(cleanCode);
        if (existingByCode.isPresent()
                && (!editMode || !existingByCode.get().getCategoryId().equals(categoryId))) {
            throw new IllegalArgumentException("Mã danh mục \"" + cleanCode + "\" đã tồn tại.");
        }

        target.setCategoryName(cleanName);
        target.setCategoryCode(cleanCode);
        target.setFlowType(resolvedFlow);
        target.setMonthlyQuota(quota);
        target.setIconColor(cleanColor);
        target.setDescription(cleanDesc != null ? cleanDesc : "");
        target.setActive(active);

        return categoryRepository.save(target);
    }

    @Override
    public void deleteCategory(Integer categoryId, Integer userId) {
        Category_24162004 existing = findByIdVisible(categoryId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục cần xóa."));
        long linkedTasks = taskRepository.countByCategoryCategoryId(existing.getCategoryId());
        if (linkedTasks > 0) {
            throw new IllegalArgumentException(
                    "Không thể xóa danh mục vì vẫn còn " + linkedTasks + " nhiệm vụ tài chính liên kết.");
        }
        categoryRepository.delete(existing);
    }

    private void attachTaskCounts(Integer userId, List<Category_24162004> categories) {
        if (categories.isEmpty() || userId == null) {
            return;
        }
        List<Object[]> rows = taskRepository.countAndSumTasksGroupedByCategoryForUser(userId);
        Map<Integer, Long> countMap = new HashMap<>();
        Map<Integer, BigDecimal> sumMap = new HashMap<>();
        for (Object[] row : rows) {
            if (row[0] != null) {
                Integer catId = ((Number) row[0]).intValue();
                if (row[1] != null) {
                    countMap.put(catId, ((Number) row[1]).longValue());
                }
                if (row[2] != null) {
                    sumMap.put(catId, row[2] instanceof BigDecimal
                            ? (BigDecimal) row[2]
                            : new BigDecimal(row[2].toString()));
                }
            }
        }
        for (Category_24162004 cat : categories) {
            cat.setTaskCount(countMap.getOrDefault(cat.getCategoryId(), 0L));
            cat.setUsedAmount(sumMap.getOrDefault(cat.getCategoryId(), BigDecimal.ZERO));
        }
    }
}
