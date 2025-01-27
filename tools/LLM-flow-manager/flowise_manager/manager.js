
 /**************************************************************
  * CONFIGURATION PROPERTIES
  *************************************************************/

var flowiseManagerPort=11000;
var proxyPort = 5051;
var dataBasePath="/data/flowise/";
var instanceLocalStorageStatus="/data/flowise/localInstancesStatus.txt";

/**************************************************************
 * DEPENDENCIES
 *************************************************************/

var express = require("express");
var http = require('http');
var bodyParser = require('body-parser');
const GelfTransport = require('winston-gelf');
var winston = require('winston')
var cp = require('child_process');
var fs = require('fs');
var pusage = require('pidusage');
var waitUntil = require('wait-until');

 /**************************************************************
  * LOGS CONFIG
  *************************************************************/

 const transformer = function transformer(logData) {
  const transformed = logData;
    switch(transformed.level){
        case 0:
            transformed.level_name="emerg"
            break;
        case 1:
            transformed.level_name="alert"
            break;
        case 2:
            transformed.level_name="crit"
            break;
        case 3:
            transformed.level_name="error"
            break;
        case 4:
            transformed.level_name="warn"
            break;
        case 5:
            transformed.level_name="notice"
            break;
        case 6:
            transformed.level_name="info"
            break;
        case 7:
            transformed.level_name="debug"
            break;
    }
  return transformed;
};

/*/*
  const options = {
    gelfPro: {
        fields: {app_name: "NodeRED", domain: "app.js"}, // optional; default fields for all messages
        filter: [], // optional; filters to discard a message
        transform: [transformer], // optional; transformers for a message
        broadcast: [], // optional; listeners of a message
        //levels: {trace:60, debug:50, info: 40, warn:30, error: 20, fatal:10}, // optional; default: see the levels section below
        aliases: {}, // optional; default: see the aliases section below
        adapterName: 'udp', // optional; currently supported "udp", "tcp" and "tcp-tls"; default: udp
        adapterOptions: { // this object is passed to the adapter.connect() method
            // common
            //host: '', // optional; default: 127.0.0.1
            //port: , // optional; default: 12201
            host: 'localhost', // optional; default: 127.0.0.1
            port: 12201, // optional; default: 12201
            // tcp adapter example
            //family: 4, // tcp only; optional; version of IP stack; default: 4
            //timeout: 1000 // tcp only; optional; default: 10000 (10 sec)
    }
  }

}

  const gelfTransport = new GelfTransport(options);

/**/
  const logger = winston.createLogger({
    transports: [
      new winston.transports.Console()
    /*/*
      , gelfTransport

    /**/
    ]
  });

/**
 * VARIABLES
 */

var listChildren = [];
//Global proxy
var usersPorts = {};

/**************************************************************
 * EXPRESS APP CREATION
 *************************************************************/

var app = express();

// Add a simple route for static content served from 'public'
app.use("/", express.static("public"));

//JSON
app.use(bodyParser.urlencoded({
    extended: false
}));
app.use(bodyParser.json());

//create status file if not exists
fs.access(instanceLocalStorageStatus, fs.constants.F_OK, (err) => {
    if(err){
         var fd = fs.openSync(instanceLocalStorageStatus, 'w');
        fs.writeSync(fd, '[]');
        fs.closeSync(fd);
    }
});

/*************************************************************
 * API CRUD for Flowise instances Management
 *************************************************************/

app.post('/createFlowiseInstance', function(req, res) {
    logger.info("[manager.js] Flowise Manager. REST Method: createFlowiseInstance(). Creating Flowise instance: "+req.body.name);
    var name = req.body.name;
    var port = req.body.port;
    var user = req.body.user;
    var code = req.body.code;
    var vertical = req.body.vertical;
    // Check if instance exists or is already defined
    var instanceFromStatusFile = getInstanceFromStatusFile(name);
    if (instanceFromStatusFile != null && instanceFromStatusFile != 'undefined'){
        logger.info("[manager.js] Flowise Manager. REST Method: createFlowiseInstance(). Error creating instance. Flowise instance "+name+" already exists.");
        res.statusCode=400;
        res.send('{"message":"instance '+name+' already exists."}');
        return;
    }
    // Check if requested port is being used by other instance
    if (!portInUse(port)) {

        var instance = {
            name: name,
            port: port,
            user: user,
            code: code,
            vertical: vertical,
            status: 'STOP'
        }
       try{
            updateInstanceToStatusFile(instance);
			logger.info("[manager.js] Flowise Manager. REST Method: createFlowiseInstance.(). Flowise instance defined successfully.")
        }catch(err){
            logger.error("[manager.js] Flowise Manager. REST Method: createFlowiseInstance.(). Error:",err);
            res.statusCode = 500;
            res.send('Error creating Flowise instance.');
        }

        res.statusCode=200;
        res.send('{"message":"instance '+name+' successfully created"}');
    }else{
		logger.error("[manager.js] Flowise Manager. REST Method: createFlowiseInstance(). Port unavailable or already in use.")
		res.statusCode = 400;
        res.send('{"message":"Port unavailable"}');
	}
});

//Deletes a flowise instance given its name
app.delete('/deleteFlowiseInstance', function(req, res) {
    logger.info("[manager.js] Flowise Manager. REST Method: deleteFlowiseInstance(). Deleting Flowise instance: "+req.body.name);
    var name = req.body.name;
    
    try{
        // kill process if started
        var instanceProcess = listChildren[name];
        if( instanceProcess != null && instanceProcess != 'undefined'){
            instanceProcess.kill();
            logger.info("[manager.js] Flowise Manager. REST Method: deleteFlowiseInstance(). Flowise instance "+name+" stopped execution.");
            // delete instances form memory arrays
            delete listChildren[name];
        }
        //delete instance from file
        deleteInstanceFromStatusFile(name);

        logger.info("[manager.js] Flowise Manager. REST Method: deleteFlowiseInstance(). Flowise instance "+name+" deleted from file.");
    }catch(err){
        logger.error("[manager.js] Flowise Manager. REST Method: deleteFlowiseInstance(). Error:",err);
        res.statusCode = 500;
        res.send('{"message":"Error deleting Flowise instance"}');
    }

    res.statusCode=200;
    res.send('{"message":"instance '+name+' successfully deleted"}');
});

// Starts a flowise instance given its name
app.post('/startFlowiseInstance',function(req,res){
    logger.info("[manager.js] Flowise Manager. REST Method: startFlowiseInstance(). Starting Flowise instance: "+req.body.name);
    var name = req.body.name;
    // get instance from status file
    var instance = getInstanceFromStatusFile(name);
    // check if it has been defined previously
    if (instance == null || instance == 'undefined'){
        logger.info("[manager.js] Flowise Manager. REST Method: startFlowiseInstance(). Error starting instance. Flowise instance "+name+" does not exist.");
        res.statusCode=404;
        res.send('{"message":"instance '+name+' does not exist."}');
        return;
    }
    // if it exists, check if it is running
    if (listChildren[name] != null && listChildren[name] != 'undefined'){
        logger.info("[manager.js] Flowise Manager. REST Method: startFlowiseInstance(). Flowise instance "+name+" is already running. Nothing else will be done.");
        res.statusCode=200;
        res.send('{"message":"instance '+name+' is already running."}');
        return;
    }
    /////new
    try{
        startFlowiseInstanceExecution(instance);
    } catch(e){
        logger.error("[manager.js] Flowise Manager. REST Method: startFlowiseInstance(). Error:",err);
        res.statusCode = 500;

        res.send('{"message":"Error starting Flowise instance."}');
        res.send('Error starting Flowise instance.');
    }
    /*
    // If not running, get instance properties
    var instancePort = instance.port;
    var user = instance.user;
    var code = instance.code;
    //Child Process: Flowise instance
    try{
		var fork = require('child_process').fork;
		var env = {
			PORT: instancePort,
            FLOWISE_USERNAME: user,
            FLOWISE_PASSWORD: code,
            IFRAME_ORIGINS:'*',
            APIKEY_PATH: '/data/flowise/'+user+'/apikeys/',
            DATABASE_PATH: '/data/flowise/'+user+'/db/',
            LOG_PATH: '/data/flowise/'+user+'/logs/',
            FLOWISE_SECRETKEY_OVERWRITE: code,
            BLOB_STORAGE_PATH: '/data/flowise/'+user+'/storage/',
            DEBUG: 'false',
            INSTANCE_NAME: name
		};

		nameChild = name;

        //create dir user if not exists
        var dir = '/data/flowise/'+user;
        if (!fs.existsSync(dir)){
            fs.mkdirSync(dir);
        }
        var apikeysDir = '/data/flowise/'+user+'/apikeys/';
        if (!fs.existsSync(apikeysDir)){
            fs.mkdirSync(apikeysDir);
        }
        var storageDir = '/data/flowise/'+user+'/storage/';
        if (!fs.existsSync(storageDir)){
            fs.mkdirSync(storageDir);
        }
        
        //create flowise instance
		listChildren[nameChild] = fork(__dirname + '/node_modules/flowise/bin/run', ['start'],{
			env: env
		});

        listChildren[nameChild].on('uncaughtException', function (err) {
            logger.error("[manager.js] Flowise Manager. REST Method: startFlowiseInstance(). Error starting Flowise instance "+ nameChild+".")
            delete usersPorts[name];
            var instanceStatusFromFile = getInstanceFromStatusFile(nameChild);
            instance.status = "STOP";
            updateInstanceToStatusFile(instance);
        });
        listChildren[nameChild].on('close', function (err) {
            logger.error("[manager.js] Flowise Manager. REST Method: startFlowiseInstance(). Flowise instance "+ nameChild+" has stopped its execution.")
            //TODO: if error happends (child dies), update status and maybe norify ?
            delete usersPorts[name];
            var instanceStatusFromFile = getInstanceFromStatusFile(nameChild);
            instance.status = "STOP";
            updateInstanceToStatusFile(instance);
        });
        instance.status = 'START';
        updateInstanceToStatusFile(instance);
        // notify proxy of active instnace
        usersPorts[name] = instancePort;

    } catch(err){
        logger.error("[manager.js] Flowise Manager. REST Method: startFlowiseInstance(). Error:",err);
        res.statusCode = 500;
        res.send('Error starting Flowise instance.');
    }
    */
    res.statusCode=200;
    res.send('{"message":"instance '+name+' successfully started on port '+instance.port+'"}');

});

//  Stops a flowise instance given its name
app.put('/stopFlowiseInstance', function(req, res) {
    logger.info("[manager.js] Flowise Manager. REST Method: stopFlowiseInstance(). Stopping Flowise instance: "+req.body.name);
    var name = req.body.name;
    try{
        // get instance from status file
        var instanceFromStatusFile = getInstanceFromStatusFile(name);
        if (instanceFromStatusFile == null || instanceFromStatusFile == 'undefined'){
            logger.info("[manager.js] Flowise Manager. REST Method: stopFlowiseInstance(). Error stopping instance. Flowise instance "+name+" does not exist.");
            res.statusCode=404;
            res.send('{"message":"instance '+name+' does not exist."}');
            return;
        }
        // kill process if started
        var instanceProcess = listChildren[name];
        if( instanceProcess != null && instanceProcess != 'undefined'){
            instanceProcess.kill();
            logger.info("[manager.js] Flowise Manager. REST Method: stopFlowiseInstance(). Flowise instance "+name+" stopped execution.");
            // delete instances form memory arrays
            delete listChildren[name];
            // notify proxy of inactive instnace
            delete usersPorts[name];
        }
        
        // modify Stastus of instance in the file if needed
        if (instanceFromStatusFile.status === "START"){
            instanceFromStatusFile.status = "STOP";
            updateInstanceToStatusFile(instanceFromStatusFile);
        }

    } catch(err){
        logger.error("[manager.js] Flowise Manager. REST Method: stopFlowiseInstance(). Error:",err);
        res.statusCode = 500;
        res.send('Error stopping Flowise instance.');
    }

    res.statusCode=200;
    res.send('{"message":"instance '+name+' successfully stopped"}');
});


// SHUT IT DOWN: Stops this process and all instances running
app.post('/stopFlowiseManager', function(req, res) {

    logger.info("[manager.js] Flowise Manager. Method: stopFlowiseManager()");

    try{
        for(childProcess in listChildren){
            var processToKill = listChildren[childProcess];
            if (processToKill != null && processToKill != undefined) {
                //Stop each instance
                processToKill.kill();
                delete listChildren[childProcess];
            }
        }
        res.statusCode = 200;
        logger.info("[manager.js] Flowise Manager. Method: stopFlowiseManager().");
        res.send('{"message":"Shutting down Flowise Manager"}');
        logger.info("[manager.js] Flowise Manager. Stopping Proxy ...");
        flowiseManagerProxy.close();
        logger.info("[manager.js] Flowise Manager. Stopping Server ...");
        server.close();
        logger.info("[manager.js] Flowise Manager. Shutdown");
        process.exit();
    }catch(err){
        logger.error("[manager.js] Flowise Manager. Method: stopFlowiseManager().",err);
        res.statusCode = 500;
        res.send(err);
    }
});


app.get('/getAllFlowiseInstances', function(req, res) {

    logger.info("[manager.js] Flowise Manager. Method: getAllFlowiseInstances(). Start reading all instances status.");
     try{
        getAllInstancesWithCurrentStatus(getAllInstancesFromStatusFile()).then(function(data) {
            var logObject={
                "timestampISO":(new Date()).toISOString(),
                "data":data
            }
            logger.info("[manager.js] Flowise Manager. Method: getAllFlowiseInstances(). Response: "+JSON.stringify(logObject));
            res.send(JSON.stringify(data));
        })
     }catch(err){
        logger.error("[manager.js] Flowise Manager. Method: getAllFlowiseInstances(). Error: ", err);
        res.statusCode = 500;
        res.send(err);
     }

});

app.post('/syncFlowiseInstancesWithCDB', function(req, res) {

    logger.info("[manager.js] Flowise Manager. Method: syncFlowiseInstancesWithCDB().");
    try{

        // 1.- Stop anything that would be running (nothing should, but just  in case)

        logger.info("[manager.js] Flowise Manager. Method: syncFlowiseInstancesWithCDB(). 1.- Stopping running instances. ");
        for(procesIndex in listChildren){
            var processToKill = listChildren[procesIndex];
            if (processToKill != null && processToKill != undefined) {

                //Kill process

                logger.info("[manager.js] Flowise Manager. Method: syncFlowiseInstancesWithCDB().KILL ChildProcess_PID: " + processToKill.pid);
                processToKill.kill();
                delete listChildren[procesIndex];

            }
        }

        logger.info("[manager.js] Flowise Manager. Method: syncFlowiseInstancesWithCDB(). 2.- synchronizing instances. ");
        // 2.- Update Status and instances with what CDB has
        var cdbInstances = req.body;
        var instancesStatus = getAllInstancesFromStatusFile(true);
        // read all instances from staus file
        syncInstancesFromCDB(instancesStatus, cdbInstances);

        // 3.- Run any active instance

        logger.info("[manager.js] Flowise Manager. Method: syncFlowiseInstancesWithCDB(). 3.- synchronizing instances. ");
        setTimeout(function() {
            restoreInstancesExecution();
            logger.info("[manager.js] Flowise Manager. Method: syncFlowiseInstancesWithCDB(). Process ended successfully.");
            res.send('OK');
        }, 1000);

    }catch(err){
        logger.error("[manager.js] Flowise Manager. Method: syncFlowiseInstancesWithCDB(). Error: ", err);
        res.statusCode = 500;
        res.send(err);
    }
});

/**************************************************************
 * CREATE SERVER
 *************************************************************/

var server = http.createServer(app);
server.listen(flowiseManagerPort);



server.on('error', (e) => {
    if (e.code == 'EADDRINUSE') {
        logger.error("[manager.js] Flowise Manager. WARNING! The management port: "+flowiseManagerPort+" is in use");
        setTimeout(() => {
            server.listen(flowiseManagerPort);
        }, 1000);
    }
});



/**************************************************************
 * START PROXY
 *************************************************************/

var flowiseManagerProxy = require('./flowise_manager_proxy.js');

//Create Server Proxy 
setTimeout(function() {
    logger.info("[manager.js] Flowise Manager. Start proxy to receive requests");
    flowiseManagerProxy.serverProxy(proxyPort, usersPorts); 
}, 1000);

/**************************************************************
 * HELPER FUNCTIONS
 *************************************************************/

/**
 * test if requested port is already in use
 */
function portInUse(port) {
    var newPort = port;
    var fd = fs.openSync(instanceLocalStorageStatus, 'r');
    var readFile = fs.readFileSync(instanceLocalStorageStatus).toString();
    fs.closeSync(fd);
    var isUsed = false;
    var localStatus = JSON.parse(readFile);
    var isPortDefined =  e => e.port === newPort;

    //if any satisfies condition
    return localStatus.some(isPortDefined);
}

/**
 * Update instance on status file
 */
function updateInstanceToStatusFile(instance){
    var fd = fs.openSync(instanceLocalStorageStatus, 'r');
    var readFile = fs.readFileSync(instanceLocalStorageStatus).toString();
    fs.closeSync(fd);
    var localStatus = JSON.parse(readFile);
    //overwrite or create new instance
    localStatus = localStatus.map(obj => obj.name===instance.name?instance: obj);
    var prevDefOfInstance = localStatus.filter(function( obj ) {
        return obj.name === instance.name;
    });
    if (prevDefOfInstance.length == 0){
        localStatus.push(instance);
    }
    //write the file again
    var fd = fs.openSync(instanceLocalStorageStatus, 'w');
    fs.writeSync(fd, JSON.stringify(localStatus,null,'\t'));
    fs.closeSync(fd);
}

/**
 * Delete instance on status file
 */
function deleteInstanceFromStatusFile(instance){
    var fd = fs.openSync(instanceLocalStorageStatus, 'r');
    var readFile = fs.readFileSync(instanceLocalStorageStatus).toString();
    fs.closeSync(fd);
    var localStatus = JSON.parse(readFile);
    //delete instance
    localStatus = localStatus.filter(function( obj ) {
        return obj.name !== instance;
    });
    //write the file again
    var fd = fs.openSync(instanceLocalStorageStatus, 'w');
    fs.writeSync(fd, JSON.stringify(localStatus,null,'\t'));
    fs.closeSync(fd);
}


/**
 * Get instance from status file
 */
function getInstanceFromStatusFile(instanceName){
    var fd = fs.openSync(instanceLocalStorageStatus, 'r');
    var readFile = fs.readFileSync(instanceLocalStorageStatus).toString();
    fs.closeSync(fd);
    var localStatus = JSON.parse(readFile);
    var prevDefOfInstance = localStatus.filter(function( obj ) {
        return obj.name === instanceName;
    });
    if (prevDefOfInstance.length == 0){
        return null;
    }
    return prevDefOfInstance[0];
}

/**
 * Gets all defined instance from status file
 */
function getAllInstancesFromStatusFile(showCode) {

    var fd = fs.openSync(instanceLocalStorageStatus, 'r');
    var readFile = fs.readFileSync(instanceLocalStorageStatus).toString();
    fs.closeSync(fd);
    var localStatus = JSON.parse(readFile);
    // delete the stored password access field "code"
    localStatus.forEach(function(v){
        if (showCode == null || showCode == undefined || showCode == false){
            delete v.code
        }
    });
    return localStatus;
}

/**
 * Reads the status file and appends its execution status
 */
function getAllInstancesWithCurrentStatus(allInstancesFromFile){


    listDataFlow = [];

    return new Promise(function(resolve, reject) {
        var indexInstance=0;

        for (var i = 0; i < allInstancesFromFile.length; i++) {
            var pid = null;
            if (listChildren[allInstancesFromFile[i].name] && allInstancesFromFile[i].status == 'START') {
                pid = listChildren[allInstancesFromFile[i].name].pid;
            }
            stats(pid, allInstancesFromFile, i).then((data) => {
                listDataFlow[indexInstance]=data;
                indexInstance++;

            })

        }


        waitUntil(1500, 8, function condition() {
            return (indexInstance>=allInstancesFromFile.length ? true : false);
        }, function done(result) {
            resolve(listDataFlow);
        });
    });


    //});
    return allInstancesFromFile;
}

/*
 * Obtains stats for a given PID of a FLowise instance
 * If instance does not respond, it will be stopped
 */

function stats(pid, allInstancesFromFile, i) {
    return new Promise((resolve, reject) => {
        var instanceName = allInstancesFromFile[i].name;
        try{
            if(pid==null){
                  resolve(allInstancesFromFile[i]);
            }else{
                pusage(pid, (err, data) => {
                    if (err) {
                        reject(err)
                    }
                    try{
                        allInstancesFromFile[i].memory = data.memory;
                        allInstancesFromFile[i].cpu = data.cpu;
                        allInstancesFromFile[i].sockets = [];
                        socketCount(pid).then(function(data3){
                            allInstancesFromFile[i].sockets = data3;
                        });
                        resolve(allInstancesFromFile[i])
                    }catch(e){
                        logger.info("[manager.js] Flowise Manager. Method: stats(). Error retrieving sockets. PID: "+pid+", Instance: "+instanceName);
                        stopFlowiseInstanceExecution(pid, instanceName);
                        reject(e);
                    }
                })
            }
        }catch(e){
            logger.error("[manager.js] Flowise Manager. Method: stats(). Error retrieving stats. PID: "+pid+", Instance: "+instanceName);
            stopFlowiseInstanceExecution(pid, instanceName);
            reject(e);
        }
    })
}

/*
 * Deletes instance from execution
 */
function stopFlowiseInstanceExecution(pid, instasnceName) {
    delete usersPorts[instasnceName];
    logger.info("[manager.js] Flowise Manager. Method: stopFlowiseInstanceExecution(). STOP ChildProcess_PID: "+pid+", Instance: "+instasnceName);
    try{
        listChildren[instasnceName].kill();
    }catch(e){
        logger.info("[manager.js] Flowise Manager. Method: stopFlowiseInstanceExecution(). ALREADY STOPPED ChildProcess_PID: "+pid+", Instance: "+instasnceName);
    }
    try{
        delete listChildren[instasnceName];
        // Get Status on file to alter its status
        var line = getInstanceFromStatusFile(instasnceName);
        line = line.status = 'STOP';
        // Update status in file
        updateInstanceToStatusFile(line);
    }catch(e){
        logger.error("[manager.js] Flowise Manager. Method: stopFlowiseInstanceExecution(). ALREADY STOPPED ChildProcess_PID: "+pid+", Instance: "+instasnceName, e);
    }
}

/*
 * Get Sockets for flowise instance PID
 */

function socketCount(pid2) {

    return new Promise((resolve, reject) => {
        try{
            if(pid2==null){
                  resolve([]);
            }
            cp.exec('lsof -i -P |grep '+pid2, function (err, data) {
                if(err)
                    resolve([]);
                var sockertInfo = data.split('\n');
                sockertInfo.pop(); //last one is always empty
                resolve( sockertInfo);
            });
        }catch(e){
            logger.error("[manager.js] Flowise Manager. Method: socketCount(). ChildProcess_PID: " + pid2, e);
             reject(e);
        }
    })
}

/*
 * Syncs instances and status with CDB data
 */
function syncInstancesFromCDB(instancesStatus, cdbInstances) {

    for(index in cdbInstances){
        var instance = cdbInstances[index];
        if (instance != undefined) {
            var prevDefOfInstance = instancesStatus.filter(function( obj ) {
                return obj.name === instance.name;
            });
            if (prevDefOfInstance.length == 0){
                console.log("---deleteme: we create a new entry:");
                // The instance is not found on the status file, then we create it
                var newInstance = {
                    name: instance.name,
                    port: instance.port,
                    user: instance.user,
                    code: instance.code,
                    vertical: instance.vertical,
                    status: instance.status
                }
                updateInstanceToStatusFile(newInstance);
            } else {
                if(prevDefOfInstance[0].status != instance.status){

                    console.log("---deleteme: we change status to:" + instance.status);
                    // CDB status prevails
                    prevDefOfInstance[0].status = instance.status;
                    // then update staus on the file
                    updateInstanceToStatusFile(prevDefOfInstance[0]);
                }
            }

        }
    }

}


/*
 * Start any instance that should be marked as START in its status
 */
function restoreInstancesExecution() {

    var instances = getAllInstancesFromStatusFile(true);
    for (index in instances){
        if(instances[index].status != null && instances[index].status != undefined && instances[index].status == "START"){
            // run it!
            try {
                logger.error("[manager.js] Flowise Manager. Method: restoreInstancesExecution(). Running instance " + instances[index].name);
                startFlowiseInstanceExecution(instances[index]);
            } catch(err){
                logger.error("[manager.js] Flowise Manager. Method: restoreInstancesExecution(). Instance could not be started. Error:",err);
            }
        }
    }

}


/**
 * Starts instance execution
 */

function startFlowiseInstanceExecution(instance){

    var name = instance.name;
    var instancePort = instance.port;
    var user = instance.user;
    var code = instance.code;
    //Child Process: Flowise instance env vars

    var fork = cp.fork;
    var env = {
        PORT: instancePort,
        FLOWISE_USERNAME: user,
        FLOWISE_PASSWORD: code,
        IFRAME_ORIGINS:'*',
        APIKEY_PATH: '/data/flowise/'+user+'/apikeys/',
        DATABASE_PATH: '/data/flowise/'+user+'/db/',
        LOG_PATH: '/data/flowise/'+user+'/logs/',
        FLOWISE_SECRETKEY_OVERWRITE: code,
        BLOB_STORAGE_PATH: '/data/flowise/'+user+'/storage/',
        DEBUG: 'false',
        INSTANCE_NAME: name
    };

    nameChild = name;
    //Directories management, each user has its own dir

    //create user dir if not exists
    var dir = '/data/flowise/'+user;
    if (!fs.existsSync(dir)){
        fs.mkdirSync(dir);
    }

    //create user api keys dir if not exists
    var apikeysDir = '/data/flowise/'+user+'/apikeys/';
    if (!fs.existsSync(apikeysDir)){
        fs.mkdirSync(apikeysDir);
    }
        //create user blob storage dir if not exists
    var storageDir = '/data/flowise/'+user+'/storage/';
    if (!fs.existsSync(storageDir)){
        fs.mkdirSync(storageDir);
    }

    //create flowise instance
    listChildren[nameChild] = fork(__dirname + '/node_modules/flowise/bin/run', ['start'],{
        env: env
    });

    listChildren[nameChild].on('uncaughtException', function (err) {
        logger.error("[manager.js] Flowise Manager. REST Method: startFlowiseInstance(). Error starting Flowise instance "+ nameChild+".")
        delete usersPorts[name];
        var instanceStatusFromFile = getInstanceFromStatusFile(nameChild);
        instance.status = "STOP";
        updateInstanceToStatusFile(instance);
    });
    listChildren[nameChild].on('close', function (err) {
        logger.error("[manager.js] Flowise Manager. REST Method: startFlowiseInstance(). Flowise instance "+ nameChild+" has stopped its execution.")
        //TODO: if error happends (child dies), update status and maybe norify ?
        delete usersPorts[name];
        var instanceStatusFromFile = getInstanceFromStatusFile(nameChild);
        instance.status = "STOP";
        updateInstanceToStatusFile(instance);
    });
    instance.status = "START";
    updateInstanceToStatusFile(instance);
    // notify proxy of active instnace
    usersPorts[name] = instancePort;
}
