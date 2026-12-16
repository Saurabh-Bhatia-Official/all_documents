package com.complexinnovators.udgms.generator.repository;
import com.complexinnovators.udgms.generator.entity.GeneratedDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface GeneratedDocumentRepository extends JpaRepository<GeneratedDocument,UUID> {}
