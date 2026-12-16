package com.complexinnovators.udgms.documenttype.repository;
import com.complexinnovators.udgms.documenttype.entity.DocumentTypeSchemaVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface DocumentTypeSchemaVersionRepository extends JpaRepository<DocumentTypeSchemaVersion,UUID> {}
