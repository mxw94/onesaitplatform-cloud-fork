/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2023 SPAIN
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *      http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.minsait.onesait.platform.business.services.documentation.diagram;

import java.util.ArrayList;
import java.util.Random;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Service
public class DiagramComposer {

	ArrayList<String> ids = new ArrayList<String>();

	public JSONObject createSeparator(int x, int y, int width, int height, int mode) {

		JSONObject separator = new JSONObject();
		separator.put("type", "$group");
		separator.put("width", 590);
		separator.put("height", 370);
		separator.put("etype", "modules");
		separator.put("identifier", "");
		separator.put("description", "");
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		separator.put("id", id);
		separator.put("x", x);
		separator.put("y", y);
		separator.put("width", width);
		separator.put("height", height);
		separator.put("open", true);
		separator.put("fixed", false);
		separator.put("validationError", "");
		JSONObject header = new JSONObject();
		header.put("enable", true);
		if (mode == 1) {
			header.put("text", "Input");
		} else if (mode == 2) {
			header.put("text", "Processing");
		} else if (mode == 3) {
			header.put("text", "Publication");
		} else if (mode == 4) {
			header.put("text", "Persistence");
		} else {
			header.put("text", "Knowledge");
		}
		header.put("fontSize", 14);
		header.put("lineHeight", 14);
		header.put("textAlign", "center");
		header.put("textVerticalAlign", "center");
		header.put("fontStyle", "normal");
		header.put("fontWeight", "500");
		header.put("fontColor", "#FFF");
		header.put("position", "top");
		header.put("editable", true);
		header.put("fill", "#333");
		header.put("height", 40);
		header.put("iconColor", "#FFF");
		header.put("identification", "module");
		header.put("closeable", true);
		separator.put("header", header);
		JSONArray properties = new JSONArray();
		JSONObject property1 = new JSONObject();
		property1.put("type", "text");
		property1.put("typeform", "text");
		property1.put("label", "Identificador");
		property1.put("property", "identifier");
		properties.put(property1);
		JSONObject property2 = new JSONObject();
		property2.put("type", "text");
		property2.put("typeform", "text");
		property2.put("label", "Descripcion");
		property2.put("property", "description");
		properties.put(property2);
		separator.put("properties", properties);
		JSONObject style = new JSONObject();
		style.put("strokeWidth", 1);
		style.put("stroke", "#CCC");
		style.put("borderStyle", "solid");
		style.put("fill", "inherit");
		style.put("overFill", "rgba(46, 204, 113, 0.1)");
		style.put("partiallyFill", "rgba(231, 76, 60, 0.1)");
		separator.put("style", style);
		JSONObject entryArea = new JSONObject();
		entryArea.put("catchArea", 100);
		entryArea.put("borderFlexible", false);
		separator.put("entryArea", entryArea);
		JSONObject exitArea = new JSONObject();
		exitArea.put("groupBehavior", "unbound");
		exitArea.put("padding", 0);
		separator.put("exitArea", exitArea);
		JSONArray groupChildren = new JSONArray();
		separator.put("groupChildren", groupChildren);

		return separator;

	}

	public JSONObject createEntity(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "entity");
		obj.put("text", "Entity");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("itemId", itemId);
		obj.put("group", "platformElement");
		obj.put("etype", "entity");
		obj.put("elementDescription", "Entity");
		obj.put("identifier", name);
		obj.put("belongsPlatform", false);
		obj.put("managedByPlatform", false);
		obj.put("description", "");
		obj.put("typedAttributes", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createFlow(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "flow");
		obj.put("text", "Flow");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("itemId", itemId);
		obj.put("group", "platformElement");
		obj.put("etype", "flow");
		obj.put("elementDescription", "Flow");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createMicroservice(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "micro");
		obj.put("text", "Microservices");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("group", "platformElement");
		obj.put("itemId", itemId);

		obj.put("etype", "micro");
		obj.put("elementDescription", "micro");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createServerless(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "serverless");
		obj.put("text", "Serverless");
		obj.put("itemId", itemId);

		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("group", "platformElement");
		obj.put("etype", "serverless");
		obj.put("elementDescription", "serverless");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createRule(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "rules");
		obj.put("text", "Rules");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("group", "platformElement");
		obj.put("etype", "rules");
		obj.put("itemId", itemId);

		obj.put("elementDescription", "rules");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createBPMEngine(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "bpmEngine");
		obj.put("text", "BPM Engine");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("group", "platformElement");
		obj.put("etype", "bpmEngine");
		obj.put("itemId", itemId);

		obj.put("elementDescription", "BPM Engine");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createApi(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "api");
		obj.put("text", "Api");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("itemId", itemId);
		obj.put("group", "platformElement");
		obj.put("etype", "api");
		obj.put("elementDescription", "Api");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createWebProject(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "webProjects");
		obj.put("text", "Web");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("itemId", itemId);

		obj.put("group", "platformElement");
		obj.put("etype", "webProjects");
		obj.put("elementDescription", "Web");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createGis(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "visoresGis");
		obj.put("text", "Gis");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("itemId", itemId);

		obj.put("group", "platformElement");
		obj.put("etype", "visoresGis");
		obj.put("elementDescription", "Gis");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createReport(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "reports");
		obj.put("text", "Report");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("itemId", itemId);
		obj.put("group", "platformElement");
		obj.put("etype", "reports");
		obj.put("elementDescription", "Report");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createDashboard(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "dashboard");
		obj.put("text", "Dashboard");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("group", "platformElement");
		obj.put("etype", "dashboard");
		obj.put("itemId", itemId);
		obj.put("elementDescription", "Dashboard");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createGadget(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "gadget");
		obj.put("text", "Gadget");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("itemId",itemId);
		obj.put("group", "platformElement");
		obj.put("etype", "gadget");
		obj.put("elementDescription", "Gadget");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createGadgetTemplate(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "gadgetTemplates");
		obj.put("text", "GadgetTemplate");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("itemId",itemId);
		obj.put("group", "platformElement");
		obj.put("etype", "gadgetsTemplates");
		obj.put("elementDescription", "Gadget Template");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createNotebook(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "notebook");
		obj.put("text", "Notebook");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("itemId",itemId);
		obj.put("group", "platformElement");
		obj.put("etype", "notebook");
		obj.put("elementDescription", "Gadget Template");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createModel(int x, int y, String name, String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "model");
		obj.put("text", "Model");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("itemId",itemId);
		obj.put("group", "platformElement");
		obj.put("etype", "model");
		obj.put("elementDescription", "Model");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createDataflow(int x, int y, String name,String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "dataFlow");
		obj.put("text", "Dataflow");
		obj.put("itemId",itemId);
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("group", "platformElement");
		obj.put("etype", "dataFlow");
		obj.put("elementDescription", "Dataflow");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createDigitalClient(int x, int y, String name,String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "digitalClient");
		obj.put("text", "Digital Client");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("itemId",itemId);
		obj.put("group", "platformElement");
		obj.put("etype", "digitalClient");
		obj.put("elementDescription", "Digital Client");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

	public JSONObject createDigitalTwin(int x, int y, String name,String itemId) {
		JSONObject obj = new JSONObject();
		obj.put("type", "digitalTwins");
		obj.put("text", "Digital Twin");
		obj.put("width", 160);
		obj.put("height", 90);
		obj.put("itemId",itemId);
		obj.put("group", "platformElement");
		obj.put("etype", "digitalTwins");
		obj.put("elementDescription", "Digital Twin");
		obj.put("identifier", name);
		obj.put("description", "");
		JSONObject preview = new JSONObject();
		preview.put("scale", 0.65);
		obj.put("preview", preview);
		obj.put("x", x);
		obj.put("y", y);
		obj.put("fixed", false);
		Random rnd = new Random();
		String id = "";
		while (id.equals("")) {
			int n = 1000000000 + rnd.nextInt(900000000);
			int m = 1000 + rnd.nextInt(9000);
			id = "u" + n + m;
		}
		ids.add(id);
		obj.put("id", id);
		obj.put("validationError", "");
		obj.put("hidden", false);
		return obj;

	}

}
