package edu.co.icesi.flujodatossensorapi.repo;

import edu.co.icesi.flujodatossensorapi.entity.Patient;
import edu.co.icesi.flujodatossensorapi.entity.RawData;
import edu.co.icesi.flujodatossensorapi.entity.Sample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository

//                                      RawData es la tabla, INT?
//                                      OPERACIONES CRUD
//Se extiende de JPA, pq tiene todos los metodos de CRUD, permite hacer, create, update, delete..
//Es un ORM Highbernet, que permite hacer relacion con la base de datos
public interface PatientRepo extends JpaRepository<Patient, Integer> {
    Optional<Patient> findByNationalId(String nationalId);
    Optional<Patient> deleteByNationalId(String nationalId);

}
