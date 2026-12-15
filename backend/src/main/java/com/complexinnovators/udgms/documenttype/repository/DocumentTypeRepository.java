package com.complexinnovators.udgms.documenttype.repository;
import com.complexinnovators.udgms.documenttype.entity.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface DocumentTypeRepository extends JpaRepository<DocumentType,UUID>{
    List<DocumentType> findAllByOrganizationIdOrderByNameAsc(UUID organizationId);
    Optional<DocumentType> findByIdAndOrganizationId(UUID id,UUID organizationId);
    boolean existsByOrganizationIdAndCode(UUID organizationId,String code);
    boolean existsByCategoryIdAndStatus(UUID categoryId,String status);
}
