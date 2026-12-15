package com.complexinnovators.udgms.category.repository;
import com.complexinnovators.udgms.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface CategoryRepository extends JpaRepository<Category,UUID> {
    List<Category> findAllByOrganizationIdOrderBySortOrderAscNameAsc(UUID organizationId);
    Optional<Category> findByIdAndOrganizationId(UUID id,UUID organizationId);
    boolean existsByOrganizationIdAndCode(UUID organizationId,String code);
    boolean existsByParentIdAndStatus(UUID parentId,String status);
}
