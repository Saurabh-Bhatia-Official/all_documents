package com.complexinnovators.udgms.generator.repository;
import com.complexinnovators.udgms.generator.entity.NumberingSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;
public interface NumberingSequenceRepository extends JpaRepository<NumberingSequence,UUID>{
 @Modifying @Query(value="insert into numbering_sequences(id,organization_id,document_type_id,period_key,last_value) values (:id,:org,:type,:period,0) on conflict (document_type_id,period_key) do nothing",nativeQuery=true)
 int reserve(@Param("id") UUID id,@Param("org") UUID org,@Param("type") UUID type,@Param("period") String period);
 @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<NumberingSequence> findByDocumentTypeIdAndPeriodKey(UUID type,String period);
}
