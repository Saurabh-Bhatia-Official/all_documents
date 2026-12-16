package com.complexinnovators.udgms.generator.repository;
import com.complexinnovators.udgms.generator.entity.GeneratedDocumentVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface GeneratedDocumentVersionRepository extends JpaRepository<GeneratedDocumentVersion,UUID> {}
