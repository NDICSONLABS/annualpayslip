package cm.ndicsonlabs.apg.repository;

import cm.ndicsonlabs.apg.entity.TaxInformation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaxInformationRepository extends JpaRepository<TaxInformation, Long> {}