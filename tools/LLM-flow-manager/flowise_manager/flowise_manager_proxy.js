var http = require('http');
var url = require('url');
var httpProxy = require('http-proxy'); 

const GelfTransport = require('winston-gelf');
var winston = require('winston')


/**************************************************************
 * LOGGING CONFIG
 *************************************************************/
/* 
  const options = {
    gelfPro: {
        fields: {app_name: "NodeRED", domain: "proxy-nodered.js"}, // optional; default fields for all messages
        filter: [], // optional; filters to discard a message
        transform: [], // optional; transformers for a message
        broadcast: [], // optional; listeners of a message
        levels: {trace:10, debug:20, info: 30, warn:40, error: 50, fatal:60}, // optional; default: see the levels section below
        aliases: {}, // optional; default: see the aliases section below
        adapterName: 'tcp', // optional; currently supported "udp", "tcp" and "tcp-tls"; default: udp
        adapterOptions: { // this object is passed to the adapter.connect() method
            // common
            host: '192.168.1.109', // optional; default: 127.0.0.1
            port: 12201, // optional; default: 12201
            // tcp adapter example
            family: 4, // tcp only; optional; version of IP stack; default: 4
            timeout: 1000 // tcp only; optional; default: 10000 (10 sec)     
    }
  }
      
}
 
  const gelfTransport = new GelfTransport(options);
 */
  const logger = winston.createLogger({
    transports: [
      new winston.transports.Console()
     // , gelfTransport
    ]
  });


/**************************************************************
 * PROXY SERVER LOGIC
 *************************************************************/



function serverProxy(_proxyPort, usersPorts) {



    proxyPort = _proxyPort;

    proxy = httpProxy.createProxyServer({});
    proxy.on('error', (e) => {
            logger.info("flowise_manager_proxy.js] Flowise Manager Proxy. ERROR creating proxy server:  " + e );
    });

    var serverProxy = http.createServer(function(req, res) {

    	var pathArray = req.url.split('/');
        var instanceName = pathArray[2];
        logger.info("flowise_manager_proxy.js] Flowise Manager Proxy. Proxy petition:  " + req.url+" redirects with name "+ instanceName );
        logger.info("flowise_manager_proxy.js] Flowise Manager Proxy. Instances running: "+JSON.stringify(usersPorts));
        if (usersPorts[instanceName] != undefined) {
            proxy.web(req, res, {
                target: 'http://localhost:' + usersPorts[instanceName]
            });
        } else {
            res.statusCode = 404;
            res.end();
            return
        }
    });

	serverProxy.on('error', (e) => {
        if (e.code == 'EADDRINUSE') {
    		logger.info("[flowise_manager_proxy.js] Flowise Manager Proxy. WARNING! Port: " + proxyPort + " is in use, Cannot start proxy");
            setTimeout(() => {
                server.listen(proxyPort);
            }, 1000);
        }
    });
	serverProxy.on('close', function(res, socket, head) {
    });
    //start proxy
    serverProxy.listen(proxyPort);

}


function close() {
    proxy.close();
}

exports.serverProxy = serverProxy;
exports.close = close;
