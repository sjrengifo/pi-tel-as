package edu.co.icesi.flujodatossensorapi.controller;

import edu.co.icesi.flujodatossensorapi.entity.Patient;
import edu.co.icesi.flujodatossensorapi.entity.Sample;
import edu.co.icesi.flujodatossensorapi.repo.PatientRepo;
import edu.co.icesi.flujodatossensorapi.repo.SampleRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin
//Tod0, debe tener el prefijo de patients, cada url
@RequestMapping("/sample")
public class SampleController {

    //Permite crear el objeto, referencia repo
    @Autowired
    private SampleRepo sampleRepo;

    //Permite crear el objeto, referencia repo
    @Autowired
    private PatientRepo patientRepo;

    //GET
    //Read
    @GetMapping("/all")
    public ResponseEntity<?> getAllSamples() {
        List<Sample> samples = sampleRepo.findAll();
        return ResponseEntity.status(200).body(samples);
    }

    //GET (muestras no asignadas)
    //Read
    @GetMapping("/unassigned")
    public ResponseEntity<?> getUnassignedSamples() {
        List<Sample> samples = sampleRepo.findByPatientIdIsNull();
        return ResponseEntity.status(200).body(samples);
    }

    //GET (muestras no asignadas)
    //Read
    @GetMapping("/assigned")
    public ResponseEntity<?> getAssignedSamples() {
        List<Sample> samples = sampleRepo.findByPatientIdIsNotNull();
        return ResponseEntity.status(200).body(samples);
    }

    //GET
    // PARA PACIENTE DETERMINADO CON ID
    @GetMapping("/{patientFkId}")
    public ResponseEntity<?> getSamplePerPatient(@PathVariable("patientFkId") int patientFkId) {
        Optional<Sample> samples = sampleRepo.findByPatientId(patientFkId);
        return ResponseEntity.status(200).body(samples);
    }

    // /3/A00404150 asocia la muestra 3 al paciente A00404150
    @PatchMapping("/{idMuestra}/{nationalIdPaciente}")
    public ResponseEntity<?> updateTaskStatus(@PathVariable int idMuestra, @PathVariable String nationalIdPaciente) {
        Optional<Sample> tempSample = sampleRepo.findById(idMuestra);
        if (tempSample.isPresent()) {
            Sample sample = tempSample.get();
            // Depronto error si paciente no existe con ese Id
            Optional<Patient> optionalPatient = patientRepo.findByNationalId(nationalIdPaciente);
            if (optionalPatient.isPresent()) {
                Patient patient = optionalPatient.get();
                sample.setPatient(patient);
                //Actualizar/Guardar
                sampleRepo.save(sample);
                return ResponseEntity.status(200).body("Se actualizo correctamente el paciente.");
            } else {
                return ResponseEntity.notFound().build();
            }
        }
        return ResponseEntity.notFound().build();
    }


    }
