package com.complexinnovators.udgms.generator.repository;
import com.complexinnovators.udgms.generator.entity.GenerationError;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface GenerationErrorRepository extends JpaRepository<GenerationError,UUID> {}
