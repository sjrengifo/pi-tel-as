const sampleText = document.getElementById("sampleText");    
const sampleChart = document.getElementById("sampleChart"); 
 
const fftText = document.getElementById("fftText");    
const fftChart = document.getElementById("fftChart");    

let sampleJSON = localStorage.getItem("sample");
console.log(sampleJSON);

// DE JSON A OBJETO
let sample = JSON.parse(sampleJSON);
console.log(sample);

sampleText.innerText += " " + sample.id;

let rawDataList = [];
//GET DATA TO GRAPH
getRawData();
getFftData();

async function getRawData() {
    let rawdataUrl = "http://localhost:8080/rawData/" + sample.id;

    let responseRawData = await fetch(rawdataUrl);
    rawDataList = await responseRawData.json();
    console.log(rawDataList);
    console.log(rawDataList.length);
    const datapoints = rawDataList;

    // Periodo en segundos (50 ms => 0.05 segundos)
    let time = -50;

    // Datos para graficar

    // SERIES AX
    let seriesax = datapoints.map( point => {
        time += 50;
        return ({x:time, y:point.ax});
    });
    console.log(seriesax);

    // SERIES AY
    time = -50;
     let seriesay = datapoints.map( point => {
        time += 50;
        return ({x:time, y:point.ay});
    });

    // SERIES AZ
    time = -50;
     let seriesaz = datapoints.map( point => {
        time += 50;
        return ({x:time, y:point.az});
    });

    // Giroscopio

    // SERIES GX
    time = -50;
    let seriesgx = datapoints.map( point => {
        time += 50;
        return ({x:time, y:point.gx});
    });

    // SERIES GY
    time = -50;
     let seriesgy = datapoints.map( point => {
        time += 50;
        return ({x:time, y:point.gy});
    });

    // SERIES GZ
    time = -50;
     let seriesgz = datapoints.map( point => {
        time += 50;
        return ({x:time, y:point.gz});
    });

    // Crear el gráfico
    new Chart(sampleChart, {
        type: 'scatter',
        data: {
            datasets: [

                {label: 'Valores t vs ax',
                data: seriesax,
                showLine: true,},

                {label: 'Valores t vs ay',
                data: seriesay,
                showLine: true,},

                {label: 'Valores t vs az',
                data: seriesaz,
                showLine: true,},

                {label: 'Valores t vs gx',
                data: seriesgx,
                showLine: true,},

                {label: 'Valores t vs gy',
                data: seriesgy,
                showLine: true,},

                {label: 'Valores t vs gz',
                data: seriesgz,
                showLine: true,}

            ]
        }, 
    });
  
}

async function getFftData() {
    let rawdataUrl = "http://localhost:8080/data/sample/" + sample.id + "/fft";

    let responseRawData = await fetch(rawdataUrl);
    rawDataList = await responseRawData.json();
    console.log(rawDataList);
    console.log(rawDataList.length);
    const datapoints = rawDataList;

    // Datos para graficar

    
    
    // SERIES AX

    let seriesfftax = datapoints.fftAx.frequency.map( (point,i) => {
        return ({x:point, y:datapoints.fftAx.spectrum[i]});
    });
 
    console.log(seriesfftax);

    // SERIES AY
    let seriesfftay = datapoints.fftAy.frequency.map( (point,i) => {
        return ({x:point, y:datapoints.fftAy.spectrum[i]});
    });
    // SERIES AZ
    let seriesfftaz = datapoints.fftAz.frequency.map( (point,i) => {
        return ({x:point, y:datapoints.fftAz.spectrum[i]});
    });

    // FOR ANTANO
    let result = [];
    for (let i=0 ; i < datapoints.frequency; i++) {
        console.log("FORFORFORFOR");
        console.log(i);
        let obj = {x:datapoints.frequency[i], y:datapoints.spectrum[i]}
        console.log(obj);
        result.push(obj);
    }


    // Crear el gráfico
    new Chart(fftChart, {
        type: 'scatter',
        data: {
            datasets: [

                {label: 'Valores frequency vs spectrum ax',
                data: seriesfftax,
                showLine: true,},
                {label: 'Valores frequency vs spectrum ay',
                data: seriesfftay,
                showLine: true,},
                {label: 'Valores frequency vs spectrum az',
                data: seriesfftaz,
                showLine: true,}

            ]
        }, 
    });
    
  
}

/*
async function getRawData() {
    //Aufgerufener Endpunkt mit Patientenkennung
    let rawdataUrl = "http://localhost:8080/rawData/" + sample.id;
    
    let responseRawData = await fetch(rawdataUrl);
    rawDataList = await responseRawData.json();
    console.log(rawDataList);
    console.log(rawDataList.length);

    // Periodo en segundos (50 ms => 0.05 segundos)
    const period = 0.05;

    // Datos para graficar
    let dataPoints = rawDataList.map((rawData, index) => {
        console.log(rawData); // Imprimir cada objeto para verificar su estructura
        // Usamos el índice para calcular el tiempo relativo (en segundos)
        return {
            t: period * index, // t en segundos (multiplicamos el índice por el periodo)
            y: rawData.ax // Graficamos 'gx' (puedes cambiarlo por 'gy', 'gz', etc.)
        };
    });
    console.log('Primeros puntos de datos:', dataPoints.slice(0, 5)); // Verifica los primeros puntos de datos

    // Crear el gráfico
    const ctx = document.getElementById('sampleChart').getContext('2d');
    new Chart(ctx, {
        type: 'scatter',
        data: {
            datasets: [{
                label: 'Valores gx vs Tiempo',
                data: dataPoints,
                showLine: true, 
            }]
        },
        options: {
            scales: {
                x: {
                    type: 'linear', // Usamos un tipo 'linear' porque ahora usamos segundos
                    title: {
                        display: true,
                        text: 'Tiempo (segundos)'
                    }
                },
                y: {
                    title: {
                        display: true,
                        text: 'Valor gx'
                    }
                }
            }
        }
    });

}
    */