package edu.co.icesi.flujodatossensorapi.controller;

import edu.co.icesi.flujodatossensorapi.entity.Patient;
import edu.co.icesi.flujodatossensorapi.entity.Sample;
import edu.co.icesi.flujodatossensorapi.repo.PatientRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

//necesito que sea endpoint
@RestController
@CrossOrigin
//Tod0, debe tener el prefijo de patients, cada url
@RequestMapping("/patients")
public class PatientController {

    //Permite crear el objeto, referencia repo
    @Autowired
    private PatientRepo patientRepo;

    //GET
    //Read
    @GetMapping("/all")
    public ResponseEntity<?> getAllPatients() {
        List<Patient> patients = patientRepo.findAll();
        return ResponseEntity.status(200).body(patients);
    }

    //POST
    //Create
    //Se recibe el paciente que llega como JSON
    @PostMapping
    public ResponseEntity<?> createPatient(@RequestBody Patient patient) {
        patientRepo.save(patient);
        return ResponseEntity.status(200).body(patient);
    }

    //PUT
    //Update

    //DELETE
    //Delete
    @DeleteMapping("/{nationalId}")
    public ResponseEntity<?> deletePatient(@PathVariable("nationalId") int nationalId) {
        patientRepo.deleteById(nationalId);
        // Eliminar con NationaID patientRepo.deleteByNationalId(nationalId);

        if (patientRepo.findById(nationalId).isEmpty()) {
            return ResponseEntity
                    .status(200)
                    .body("El Paciente fue elimiando");
        } else {
            return ResponseEntity
                    .status(401)
                    .body("El identificador/paciente no existe");
        }
    }

    //Get
    @GetMapping("/{patientId}")
    public ResponseEntity<?> findPatientSamples(@PathVariable("patientId") int patientId) {
        Optional<Patient> tempPatient = patientRepo.findById(patientId);

        if (tempPatient.isPresent()) {
            List<Sample> samples = tempPatient.get().getSamples();
            return ResponseEntity
                    .status(200)
                    .body(samples);
        } else {
            return ResponseEntity
                    .status(401)
                    .body("El identificador/paciente no existe");
        }
    }

}
