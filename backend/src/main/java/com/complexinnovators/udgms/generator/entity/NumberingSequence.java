package com.complexinnovators.udgms.generator.entity;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="numbering_sequences",uniqueConstraints=@UniqueConstraint(columnNames={"document_type_id","period_key"}))
public class NumberingSequence {
 @Id private UUID id; @Column(name="organization_id",nullable=false,updatable=false) private UUID organizationId; @Column(name="document_type_id",nullable=false,updatable=false) private UUID documentTypeId;
 @Column(name="period_key",nullable=false,length=20,updatable=false) private String periodKey; @Column(name="last_value",nullable=false) private long lastValue;
 protected NumberingSequence(){} public NumberingSequence(UUID org,UUID type,String period){id=UUID.randomUUID();organizationId=org;documentTypeId=type;periodKey=period;lastValue=0;}
 public long next(long startAt){if(lastValue==0)lastValue=Math.max(1,startAt);else lastValue++;return lastValue;}
}
