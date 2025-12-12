package edu.co.icesi.flujodatossensorapi.controller;

import edu.co.icesi.flujodatossensorapi.entity.Patient;
import edu.co.icesi.flujodatossensorapi.entity.RawData;
import edu.co.icesi.flujodatossensorapi.entity.Sample;
import edu.co.icesi.flujodatossensorapi.repo.PatientRepo;
import edu.co.icesi.flujodatossensorapi.repo.SampleRepo;
import edu.co.icesi.flujodatossensorapi.repo.SensorDataRepo;
import edu.co.icesi.flujodatossensorapi.util.DFTUtils;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@CrossOrigin
public class SensorDataController {

    //Permite crear con objeto sin new, el autowired
    @Autowired
    private SensorDataRepo sensorDataRepo;

    @Autowired
    private SampleRepo sampleRepo;

    @Autowired
    private PatientRepo patientRepo;

    @Autowired
    private MqttClient mqttClient;
    // Inyectar el cliente MQTT

    //getRawData to graph
    @GetMapping("/rawData/{sampleId}")
    public ResponseEntity<?> getRawData(@PathVariable int sampleId) {

        List<RawData> rawDataList = sensorDataRepo.findBySamples_Id(sampleId);

        if (!rawDataList.isEmpty()) {
            return ResponseEntity
                    .status(200)
                    .body(rawDataList);
        }

        return ResponseEntity
                .status(400)
                .body("No hay registros con ese sample id # " + sampleId);

    }

    //getRawData to graph
    @GetMapping("/data/sample/{sampleId}/fft")
    public ResponseEntity<?> calculateFourierSpectrumBySampleId(@PathVariable int sampleId) {

        List<RawData> rawDataList = sensorDataRepo.findBySamples_Id(sampleId);
        Double[] ax = rawDataList.stream().map(
                 rawData -> rawData.getAx()
        ).toArray(Double[]::new);

        Double[] ay = rawDataList.stream().map(
                rawData -> rawData.getAy()
        ).toArray(Double[]::new);
        Double[] az = rawDataList.stream().map(
                rawData -> rawData.getAz()
        ).toArray(Double[]::new);

        //Double -> double
        double[] axdouble = new double[ax.length];
        for (int i = 0; i < ax.length; i++) {
            axdouble[i] = ax[i];
        }

        double[] aydouble = new double[ay.length];
        for (int i = 0; i < ay.length; i++) {
            aydouble[i] = ay[i];
        }
        double[] azdouble = new double[az.length];
        for (int i = 0; i < az.length; i++) {
            azdouble[i] = az[i];
        }

        // Normalizar senales antes de DFT
        axdouble = DFTUtils.normalize(axdouble);
        aydouble = DFTUtils.normalize(aydouble);
        azdouble = DFTUtils.normalize(azdouble);

        double[] dftAx = DFTUtils.dftSpectrum(axdouble);
        double[] dftAy = DFTUtils.dftSpectrum(aydouble);
        double[] dftAz = DFTUtils.dftSpectrum(azdouble);


        //Frecuencias
        double[] freqsAx = DFTUtils.dftFreq(axdouble, 20);

        double[] freqsAy = DFTUtils.dftFreq(aydouble, 20);
        double[] freqsAz = DFTUtils.dftFreq(azdouble, 20);


        HashMap<String, Object> mapfftAx = new HashMap<>();
        mapfftAx.put("spectrum", dftAx);
        mapfftAx.put("frequency", freqsAx);

        HashMap<String, Object> mapfftAy = new HashMap<>();
        mapfftAy.put("spectrum", dftAy);
        mapfftAy.put("frequency", freqsAy);
        HashMap<String, Object> mapfftAz = new HashMap<>();
        mapfftAz.put("spectrum", dftAz);
        mapfftAz.put("frequency", freqsAz);

        //FFT DATA
        HashMap<String, Object> fftDataMap = new HashMap<>();
        fftDataMap.put("fftAx", mapfftAx);
        fftDataMap.put("fftAy", mapfftAy);
        fftDataMap.put("fftAz", mapfftAz);


        return ResponseEntity.status(200).body(fftDataMap);

    }


    /*
    //getRawData to graph
    @GetMapping("/rawData/{sampleId}")
    public ResponseEntity<?> getRawData(@PathVariable int sampleId) {

        // CAMBIAR PARA UTILIZAR SAMPLEID de SensorDataRepo

        Optional<Sample> sampleToFindRawdataLinked = sampleRepo.findById(sampleId);
        // Buscar todas los registros asociados a la sample seleccionada

        //Existe Sample
        if (sampleToFindRawdataLinked.isPresent()) {
            //FindRawDataBy obteniendo de optional de smp
            //Init Rawdata
            List<RawData> rawDataList = sensorDataRepo.findBySamples(sampleToFindRawdataLinked.get());

            if (!rawDataList.isEmpty()) {
                return ResponseEntity
                        .status(200)
                        .body(rawDataList);
            }
        }

        return ResponseEntity
                .status(400)
                .body("No hay registros con ese sample id # " + sampleId);

    }
     */

    //Envio un daato a la base de datos
    @PostMapping("sensor")
    public ResponseEntity<?> addSensorData(@RequestBody RawData sensorData) {
        // .save guarda archivo
        sensorDataRepo.save(sensorData);

        return ResponseEntity.status(200).body(sensorData);
    }

    //Enviar un ArrayList de datos y almacenlos en la base de datos
    @PostMapping("sensors")
    public ResponseEntity<?> addSensorData(@RequestBody List<RawData> sensorData) {

        //Crear paciente
        /*
        Patient patient = new Patient();
        patient.setFirstName("Samuel");
        patient.setLastName("Rengifo");
        patient.setNationalId("A00404150");
        Optional<Patient> dbPatient = patientRepo.findByNationalId(patient.getNationalId());
        if (dbPatient.isEmpty()) {
            patientRepo.save(patient);
        }
         */

        //Creamos la instacia de la muestra
        Sample sample = new Sample();
        sample.setSamplingRate(20.0);
        sample.setTimestamp(new Date().getTime());
        //sample.setPatient(patient);

        sampleRepo.save(sample);

        for(int i=0;i<sensorData.size();i++) {
            sensorData.get(i).setSamples(sample);
        }
        sensorDataRepo.saveAll(sensorData);

        return ResponseEntity.status(200).body("Datos almacenados");
    }

    //Enviar un ArrayList de datos y almacer en la base de datos relacionado con paciente
    @PostMapping("sensors/{patientId}")
    public ResponseEntity<?> addSensorData(@RequestBody List<RawData> sensorData, @PathVariable("patientId") int patientId) {

        //Creamos la instacia de la muestra
        Sample sample = new Sample();
        sample.setSamplingRate(20.0);
        sample.setTimestamp(new Date().getTime());

        //Asociar paciente
        Optional<Patient> dbPatient = patientRepo.findById(patientId);
        if (dbPatient.isPresent()) {
            Patient patient = dbPatient.get();
            sample.setPatient(patient);
        }

        sampleRepo.save(sample);

        for(int i=0;i<sensorData.size();i++) {
            sensorData.get(i).setSamples(sample);
        }
        sensorDataRepo.saveAll(sensorData);

        // Enviar mensaje MQTT de prueba finalizada
        String mqttMessage = "pruebaFinalizada:" + sample.getId();
        MqttMessage message = new MqttMessage(mqttMessage.getBytes());
        message.setQos(1);

        try {
            mqttClient.publish("icesi/telematica", message);
        } catch (MqttException e) {
            throw new RuntimeException(e);
        }

        System.out.println("Mensaje MQTT enviado: " + mqttMessage);


        return ResponseEntity.status(200).body("Datos almacenados");
    }

    //Crear Paciente
    @PostMapping("crearPaciente")
    public ResponseEntity<?> crearPaciente(@RequestBody Patient patient) {
        // .save guarda archivo
        Optional<Patient> dbPatient = patientRepo.findByNationalId(patient.getNationalId());
        if (dbPatient.isEmpty()) {
            patientRepo.save(patient);
            return ResponseEntity.status(200).body(patient);

        }
        return ResponseEntity.status(409).body("El paciente ya esta registrado");

    }

    //Guardar
    @PostMapping("saveSensorRawData")
    public ResponseEntity<?> saveSensorRawData(@RequestBody List<RawData> sensorData) {
        // .save guarda archivo
        sensorDataRepo.saveAll(sensorData);
        return ResponseEntity.status(200).body(sensorData);
    }

    /*
    //GET /sample/id
    @GetMapping("/sample/{identificador}")
    public ResponseEntity<?> getMeasurement(@PathVariable("identificador") int identificador) {
        Optional<Sample> sampleDb = sampleRepo.findById(identificador);

        if (sampleDb.isPresent()) {
            String get = "GET";
            return ResponseEntity
                    .status(200)
                    .body(sampleDb.get());
        } else {
            return ResponseEntity
                    .status(401)
                    .body("El identificador esta vacio");
        }
    }
     */

    //GET Pacientes registrados
    @GetMapping("/getPatients")
    public ResponseEntity<?> getPatients() {

        // Buscar tod0s los pacientes pacientes en el repo
        List<Patient> patients = patientRepo.findAll();

        if (!patients.isEmpty()) {
            return ResponseEntity
                    .status(200)
                    .body(patients);
        } else {
            return ResponseEntity
                    .status(400)
                    .body("No hay usuarios registrados");
        }
    }

    //http://127.0.0.1:5500
    @GetMapping("/hello")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.status(200).body("Hello World");
    }


}
