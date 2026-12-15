package com.complexinnovators.udgms.template.repository;
import com.complexinnovators.udgms.template.entity.Template;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface TemplateRepository extends JpaRepository<Template,UUID>{
    List<Template> findAllByOrganizationIdOrderByNameAsc(UUID organizationId);
    Optional<Template> findByIdAndOrganizationId(UUID id,UUID organizationId);
    boolean existsByDocumentTypeIdAndStatus(UUID documentTypeId,String status);
}
