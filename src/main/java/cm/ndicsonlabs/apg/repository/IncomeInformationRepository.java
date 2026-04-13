package cm.ndicsonlabs.apg.repository;

import cm.ndicsonlabs.apg.entity.IncomeInformation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IncomeInformationRepository extends JpaRepository<IncomeInformation, Long> {}
