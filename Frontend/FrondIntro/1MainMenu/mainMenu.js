// Referencia los elementos del DOM
const patientsContainer = document.getElementById("patientsContainer");

getPatients();

let list = [];
// Se hace sin await pq es una operacion de networking

//Se le pasa el event para prevenir el default

function goToPatientSamples(id){
    //Hacer almacenamiento
    let foundPatient;
    for(let i=0 ; i < list.length ; i++){
        if (list[i].id === id) {
            foundPatient = list[i];
            break;
        }
        // PD1 Cambiar por funcion find()
    }
    console.log(foundPatient)
    localStorage.setItem("patient", JSON.stringify(foundPatient));

    //Permite redirigir a la pagina
    location.href = "../2MuestrasPaciente/patientSamples.html"
    //alert("Go to patient Samples: " + id);

}

async function getPatients() {
    let response = await fetch("http://localhost:8080/patients/all");
    list = await response.json();
    console.log(list);
    console.log(list.length);
    let content = "";
    for(let i=0; i<list.length; i++){
        content += `<div class="card" style="width: 18rem;">
        <img src="${list[i].imageUrl}" class="card-img-top" alt="...">
        <div class="card-body">
            <h5 class="card-title">${list[i].firstName} ${list[i].lastName} </h5>
            <p class="card-text">${list[i].nationalId}</p>
            <button onclick="goToPatientSamples(${list[i].id})" class="btn btn-primary">Ver muestras</button>
        </div>
        </div>`
    }

    patientsContainer.innerHTML = content;

}

