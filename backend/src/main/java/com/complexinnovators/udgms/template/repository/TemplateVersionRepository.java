package com.complexinnovators.udgms.template.repository;
import com.complexinnovators.udgms.template.entity.TemplateVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface TemplateVersionRepository extends JpaRepository<TemplateVersion,UUID>{
    List<TemplateVersion> findAllByTemplateIdOrderByVersionNoDesc(UUID templateId);
    Optional<TemplateVersion> findByTemplateIdAndVersionNo(UUID templateId,int versionNo);
    Optional<TemplateVersion> findTopByTemplateIdOrderByVersionNoDesc(UUID templateId);
    boolean existsByTemplateIdAndStatus(UUID templateId,String status);
}
