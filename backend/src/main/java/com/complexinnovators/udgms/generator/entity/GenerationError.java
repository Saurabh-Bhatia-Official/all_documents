package com.complexinnovators.udgms.generator.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="generation_errors")
public class GenerationError {
 @Id private UUID id; @Column(name="job_id",nullable=false,updatable=false) private UUID jobId; @Column(name="error_code",nullable=false,length=40) private String errorCode;
 @Column(name="error_path",length=500) private String errorPath; @Column(nullable=false,length=1000) private String message; @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 protected GenerationError(){} public GenerationError(UUID job,String code,String path,String message){id=UUID.randomUUID();jobId=job;errorCode=code;errorPath=path;this.message=message;createdAt=Instant.now();}
}
