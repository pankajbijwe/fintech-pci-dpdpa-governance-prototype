package com.demo.consent.repository;
import com.demo.consent.entity.ConsentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ConsentRepository extends JpaRepository<ConsentEntity,String> {
  List<ConsentEntity> findByCustomerIdOrderByGrantedAtDesc(String customerId);
  Optional<ConsentEntity> findFirstByCustomerIdAndPurposeAndStatus(String customerId,String purpose,String status);
  long countByStatus(String status);
}
