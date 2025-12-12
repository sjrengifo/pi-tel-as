const patientName = document.getElementById("patientName");
const startSampleButton = document.getElementById("startSampleButton");
const samplesContainer = document.getElementById("samplesContainer");

let patientJSON = localStorage.getItem("patient");
console.log(patientJSON);

// DE JSON A OBJETO
let patient = JSON.parse(patientJSON);
console.log(patient);

// patientName.innerText = ${patient.firstName} ${patient.lastName};
patientName.innerText = patient.firstName + " " + patient.lastName;

getPatientSamples();
let sampleList = [];

//Show Patient Samples
async function getPatientSamples() {
    //Aufgerufener Endpunkt mit Patientenkennung
    let samplesUrl = "http://localhost:8080/patients/" + patient.id;
    
    let responseSamples = await fetch(samplesUrl);
    sampleList = await responseSamples.json();
    console.log(sampleList);
    console.log(sampleList.length);
    let content = "";
    for(let i=0; i<sampleList.length; i++){
        // Formatear la fecha
        const formattedDate = formatDate(sampleList[i].timestamp);

        content += `<div class="card" style="width: 18rem;">
        <div class="card-body">
            <h5 class="card-title">Muestra ${sampleList[i].id} </h5>
            <p class="card-text">${formattedDate}</p>
            <button onclick="goSampleGraph(${sampleList[i].id})" class="btn btn-primary">Ver grafica</button>
        </div>
        </div>`
    }

    samplesContainer.innerHTML = content;

}

// Función para formatear la fecha
function formatDate(timestamp) {
    const date = new Date(timestamp); // Crear un objeto Date desde el timestamp

    // Opciones para formatear la fecha y hora
    const options = {
        weekday: 'long', // Día de la semana, como "lunes"
        day: 'numeric', // Día del mes
        month: 'long', // Mes completo, como "octubre"
        year: 'numeric', // Año
        hour: '2-digit', // Hora (en formato 12 horas)
        minute: '2-digit', // Minutos
        hour12: true // Formato de 12 horas (AM/PM)
    };

    // Usamos el método toLocaleString() para formatear la fecha
    return date.toLocaleString('es-ES', options);
}

// Envio solicitud a ESP32

//MQTT Connection Settings
//Host: broker.hivemq.com
const url = "broker.emqx.io";
//Websocket Port: 8083
const port = Number(8083);
// DOS MISMOS USUARIOS EN EL MQTT Rechazara la conexion
const username = "icesiRengifo";

const client = new Paho.MQTT.Client(url, port, username);

client.connect({
    onSuccess:function(){
        console.log("Conectado");
        client.subscribe("icesi/telematica");
    }
});

// Validador si estamos esperando una prueba
let waitingForTestCompletion = false;
let currentTestId = null;

// CALLBACK / Handler para mensajes MQTT entrantes
client.onMessageArrived = function(message) {
    console.log("Mensaje MQTT recibido:", message.payloadString);
    
    // Verificar si es el mensaje de prueba finalizada
    if (message.payloadString.startsWith("pruebaFinalizada:")) {
        const testId = parseInt(message.payloadString.split(":")[1]);
        console.log("✅ Prueba finalizada, ID:", testId);
        
        // Si anteriormente con el boton, se esta esperando una prueba, procesar la finalizacion
        if (waitingForTestCompletion) {
            handleTestCompletion(testId);
        }
    }
};

startSampleButton.addEventListener("click", goSensorGo);

function goSensorGo(){
    
    if (!client.isConnected()) {
        console.error("❌ Cliente MQTT no conectado");
        return;
    }

    try {
        let mqttPackage = new Paho.MQTT.Message("comenzarPrueba:" + patient.id);
        mqttPackage.destinationName = "icesi/telematica";
        
        // Enviar el mensaje
        client.send(mqttPackage);
        console.log("✅ Mensaje enviado: comenzarPrueba:" + patient.id);
        startSampleButton.innerText = "Prueba en progreso...";

        // Cambiar clases del boton
        startSampleButton.classList.remove("btn-primary");
        startSampleButton.classList.add("btn-custom-progress");
        startSampleButton.disabled = true;

        // Activar el flag de espera
        waitingForTestCompletion = true;
        console.log("DESDE SENSORGO() | Esperando finalización de prueba...");
        
    } catch (error) {
        console.error("❌ Error en client.send():", error);
    }
}

function goSampleGraph(id){
    //Hacer almacenamiento
    let foundSample = sampleList.find(item => item.id === id);  // Utilizando find()

    console.log(foundSample)
    localStorage.setItem("sample", JSON.stringify(foundSample));

    // Resetear el estado antes de redirigir
    waitingForTestCompletion = false;
    currentTestId = null;

    //Permite redirigir a la pagina
    location.href = "../3GraficaMuestra/grafica.html"
}

// Función para handlear la finalización de la prueba
async function handleTestCompletion(testId) {
    
    try {
        // Actualizar la lista de muestras ya que si no
        // pues al no recargar la listas no aparecera la nueva
        console.log("Actualizando lista de muestras...");
        await getPatientSamples();
        console.log("Lista de muestras actualizada");
        
        // Paso 2: Buscar la nueva muestra en la lista actualizada
        const newSample = sampleList.find(item => item.id === testId);
        
        if (newSample) {
                 goSampleGraph(testId);
        } else {
            console.error("No se encontró la nueva muestra con ID:", testId);
            // Restaurar el botón en caso de error
            resetButton();
        }
        
    } catch (error) {
        console.error("❌ Error en handleTestCompletion:", error);
        resetButton();
    }
}

// Función para resetear el botón
function resetButton() {
    startSampleButton.innerText = "Tomar muestra";
    startSampleButton.classList.remove("btn-custom-progress");
    startSampleButton.classList.add("btn-primary");
    startSampleButton.disabled = false;
    waitingForTestCompletion = false;
    currentTestId = null;
}