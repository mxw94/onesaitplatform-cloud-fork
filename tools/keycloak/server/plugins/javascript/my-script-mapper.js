URI = Java.type("java.net.URI");
HttpClient = Java.type("java.net.http.HttpClient");
HttpRequest = Java.type("java.net.http.HttpRequest");
BodyHandlers = Java.type("java.net.http.HttpResponse.BodyHandlers");
StringReader = Java.type("java.io.StringReader");
Json = Java.type("javax.json.Json");

var url = "http://localhost:19100/api-manager/server/api/v1/project/?X-OP-APIKey=5184897cc8634b0a808a3d2c2d8a6321";
var httpClient = HttpClient.newBuilder()
	.build();
var httpRequest = HttpRequest.newBuilder()
	.uri(URI.create(url))
	.header("Content-Type", "application/json; charset=UTF-8")
	.GET()
	.build();
var response = httpClient.send(httpRequest, BodyHandlers.ofString());
var jsonReader = Json.createReader(new StringReader(response.body()));
var jsonObj = jsonReader.readArray();
jsonReader.close();
var deploy = jsonObj.getJsonObject(0).getJsonObject("deploy");
exports = deploy
