package edu.co.icesi.flujodatossensorapi.repo;

import edu.co.icesi.flujodatossensorapi.entity.Patient;
import edu.co.icesi.flujodatossensorapi.entity.RawData;
import edu.co.icesi.flujodatossensorapi.entity.Sample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository

//                                      RawData es la tabla, INT?
//                                      OPERACIONES CRUD
public interface SampleRepo extends JpaRepository<Sample, Integer> {
    Optional<Sample> findByPatientId(int patientFkId);
    List<Sample> findByPatientIdIsNull();
    List<Sample> findByPatientIdIsNotNull();

}
