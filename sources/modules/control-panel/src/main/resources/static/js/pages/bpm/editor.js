const fullscreenButton = document.getElementById("fullscreenButton");
let selectedParticipantHelper = null;
const fullscreenIcon = document.getElementById("fullscreenIcon");
const fullscreenElement = document.getElementById("fullscreenElement");
var isFullScreen = false;
let isTemplateItem = false;
function fullScreen() {
  if (!isFullScreen) {
    if (document.fullscreenEnabled) {
      fullscreenElement.requestFullscreen();
      fullscreenIcon.classList.remove("fa-arrows-alt");
      fullscreenIcon.classList.add("fa-compress");
      isFullScreen = true;
    } else {
      alert(
        "La función de pantalla completa no está disponible en este navegador."
      );
    }
  } else {
    if (document.exitFullscreen) {
      document.exitFullscreen();
      fullscreenIcon.classList.remove("fa-compress");
      fullscreenIcon.classList.add("fa-arrows-alt");
      isFullScreen = false;
    }
  }
}
async function openUploadModal() {
  $("#diagramName").val(document.getElementById("identification").value);

  $("#diagramUploadModal").modal("show");
}
async function submitForm() {
  const path = window.location.pathname;

  const mode = path.includes("/update/") ? "update" : "create";

  const dataResponse = await getData(mode, true);

  const name = document.getElementById("processName").value;
  const diagramName = document.getElementById("diagramName").value;
  const tenantId = document.getElementById("tenantsSelect").value;
  const formData = new FormData();

  formData.append("name", name);
  formData.append("tenantId", tenantId);
  formData.append("diagramId", dataResponse.id);
  const { xml } = await bpmnModeler.saveXML({ format: true });

  const fileBlob = new Blob([xml], { type: "application/xml" });
  const file = new File([fileBlob], diagramName + ".bpmn");

  formData.append("data", file);

  $.ajax({
    type: "POST",
    url: "/controlpanel/bpm/upload",
    data: formData,
    contentType: false,
    processData: false,
    success: function (response) {
      console.log("Respuesta de la solicitud AJAX (upload): ", response);
      toastr.success(bpmTranslations.uploadSuccess);

      $("#diagramUploadModal").modal("hide");
      var identificationValue = $("#identification").val();

      if (mode === "create" && dataResponse.id) {
        $("#createTextBread").text(identificationValue);
        $("#createText").text(identificationValue);
        $("#identification").prop("disabled", true);
        var newUrl = `/controlpanel/bpm/bpm-diagram/update/${dataResponse.id}`;
        history.pushState({}, "", newUrl);
      }
    },
    error: function (xhr, status, error) {
      if (xhr.responseText) {
        var responseJSON;
        try {
          responseJSON = JSON.parse(xhr.responseText);
        } catch {
          console.warn("No JSON answer");
        }

        if (
          typeof responseJSON === "object" &&
          responseJSON !== null &&
          responseJSON.message &&
          responseJSON.type
        ) {
          toastr.error(
            bpmTranslations.uploadError,
            responseJSON.type + ": " + responseJSON.message
          );
        } else {
          toastr.error(bpmTranslations.uploadError, xhr.responseText);
        }
      } else {
        toastr.error(uplaodError);
      }
      console.error("Error en la solicitud AJAX de upload: ", error);
    },
  });
}
const getTenants = () => {
  const dataService = $.ajax({
    url: "/controlpanel/bpm/listRest",
    type: "GET",
    success: function (data) {
      var tenantsSelect = $("#tenantsSelect");
      tenantsSelect.empty();

      for (var i = 0; i < data.tenants?.length; i++) {
        tenantsSelect.append(
          '<option value="' +
            data.tenants[i] +
            '">' +
            data.tenants[i] +
            "</option>"
        );
      }
      tenantsSelect.selectpicker("refresh");
      return data;
    },
    error: function () {
      console.error("Error al obtener datos de tenants");
    },
  });
  document.getElementById("processName").addEventListener("input", function () {
    const submitButton = document.getElementById("submitProcess");
    submitButton.disabled =
      this.value.trim() === "" ||
      document.getElementById("tenantsSelect").value.trim() === "";
  });

  document
    .getElementById("tenantsSelect")
    .addEventListener("change", function () {
      const submitButton = document.getElementById("submitProcess");
      submitButton.disabled =
        this.value.trim() === "" ||
        document.getElementById("processName").value.trim() === "";
    });
  return dataService;
};
getTenants();
var container = $("#js-drop-zone");

var canvas = $("#js-canvas");

const xmlData = `<?xml version="1.0" encoding="UTF-8"?>
<bpmn2:definitions xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:bpmn2="http://www.omg.org/spec/BPMN/20100524/MODEL" xmlns:bpmndi="http://www.omg.org/spec/BPMN/20100524/DI" xmlns:dc="http://www.omg.org/spec/DD/20100524/DC" id="sample-diagram" targetNamespace="http://bpmn.io/schema/bpmn" xsi:schemaLocation="http://www.omg.org/spec/BPMN/20100524/MODEL BPMN20.xsd">
  <bpmn2:process id="Process_1" isExecutable="false">
    <bpmn2:startEvent id="StartEvent_1" />
    <bpmn2:endEvent id="EndEvent_1" />
  </bpmn2:process>
  <bpmndi:BPMNDiagram id="BPMNDiagram_1">
    <bpmndi:BPMNPlane id="BPMNPlane_1" bpmnElement="Process_1">
      <bpmndi:BPMNShape id="_BPMNShape_StartEvent_2" bpmnElement="StartEvent_1">
        <dc:Bounds x="200" y="100" width="36" height="36" />
      </bpmndi:BPMNShape>
    </bpmndi:BPMNPlane>
  </bpmndi:BPMNDiagram>
</bpmn2:definitions>
`;
if (!xmlData) openDiagram(xmlData);

bpmnModeler.on("import.done", function (event) {
  getTemplates();
  updateButtons();
});
bpmnModeler.on("commandStack.changed", function (event) {
  updateButtons();
});

bpmnModeler.on("element.changed", (event) => {
  const element = event.element;
  if (element.type === "bpmn:Participant") {
    console.log("Elemento participante cambiado:", element);
    selectedParticipantHelper = element;
  }
});
bpmnModeler.on("shape.added", (event) => {
  const element = event.element;
  const path = window.location.pathname;

  bpmnModeler.get("elementTemplatesLoader").setTemplates(templates);

  const mode = path.includes("/update/") ? "update" : "create";
  if (mode !== "update") {
    // Detectar si es un Participant
    if (element.type === "bpmn:Participant") {
      toastr.info(
        "El primer Participant hereda automáticamente el ID del proceso inicial. " +
          "Este ID no puede ser modificado a menos que el Participant sea eliminado. " +
          "Los Participants adicionales tendrán procesos con IDs generados aleatoriamente.",
        "Los IDs generados se pueden modificar directamente en el editor.",
        +"Si cambias el identificador con participante creado, solo se cambiara el titulo del collaborator",
        {
          timeOut: 10000,
          extendedTimeOut: 5000,
          closeButton: true,
          progressBar: true,
          positionClass: "toast-top-center",
          newestOnTop: true,
        }
      );
    }
  }
});
var downloadLink = $("#js-download-diagram-2");
var downloadSvgLink = $("#js-download-svg-2");

$(".buttons a").click(function (e) {
  if (!$(this).is(".active")) {
    e.preventDefault();
    e.stopPropagation();
  }
});

function setEncoded(link, name, data) {
  var encodedData = encodeURIComponent(data);

  if (data) {
    link.addClass("active").attr({
      href: "data:application/bpmn20-xml;charset=UTF-8," + encodedData,
      download: name,
    });
  } else {
    link.removeClass("active");
  }
}
const openFileButton = document.getElementById("openFileButton");
const fileInput = document.getElementById("fileInput");

openFileButton.addEventListener("click", function () {
  const identificationValue = $("#identification").val();

  if (!identificationValue) {
    toastr.error("Por favor, ingrese un valor para el campo 'identification'.");
    return; // Detener la ejecución si el campo está vacío
  }
  fileInput.click();
});

function handleFileSelect(file, callback) {
  var reader = new FileReader();

  reader.onload = function (e) {
    var xml = e.target.result;
    callback(xml);
  };

  reader.readAsText(file);
}

fileInput.addEventListener("change", function (event) {
  const file = event.target.files[0];

  handleFileSelect(file, function (xml) {
    openDiagram(xml);
  });
});

var exportArtifacts = async function (e) {
  try {
    const { svg } = await bpmnModeler.saveSVG();

    setEncoded(downloadSvgLink, "diagram.svg", svg);
  } catch (err) {
    console.error("Error happened saving SVG: ", err);

    setEncoded(downloadSvgLink, "diagram.svg", null);
  }

  try {
    const { xml } = await bpmnModeler.saveXML({ format: true });

    setEncoded(downloadLink, "diagram.bpmn", xml);
  } catch (err) {
    console.log("Error happened saving XML: ", err);

    setEncoded(downloadLink, "diagram.bpmn", null);
  }
};
async function updateButtons() {
  const identificationValue = $("#identification").val();
  const descriptionValue = $("#description").val();

  const areInputsFilled =
    identificationValue.trim() !== "" && descriptionValue.trim() !== "";
  const canvas = bpmnModeler.get("canvas");
  const hasDiagramContent = canvas.getRootElement().children?.length;
  const errorForm =
    identificationValue.trim().length >= 5 &&
    descriptionValue.trim().length >= 5 && 
    !identificationValue.includes(" ");

  $(".buttons-left a").attr("disabled", hasDiagramContent === 0);
  $("#openTemplatesModal").prop("disabled", hasDiagramContent === 0);
  $("#create-button").attr(
    "disabled",
    !areInputsFilled || hasDiagramContent === 0 || !errorForm
  );
  $("#save-button").attr(
    "disabled",
    !areInputsFilled || hasDiagramContent === 0 || !errorForm
  );

  if (hasDiagramContent > 0) {
    console.log("El diagrama ha cambiado y tiene contenido.");
    $(".buttons a").addClass("active");
    await exportArtifacts();

    const identificationValue = $("#identification").val();
    const modeling = bpmnModeler.get("modeling");
    const elementRegistry = bpmnModeler.get("elementRegistry");

    let collaborationElement;
    let processElement;
    const allElements = elementRegistry.getAll();

    for (let i = 0; i < allElements.length; i++) {
      const element = allElements[i];

      if (element.type === "bpmn:Collaboration") {
        collaborationElement = element;
      } else if (element.type === "bpmn:Process") {
        processElement = element;
      }
    }

    if (
      collaborationElement &&
      collaborationElement.id !== identificationValue
    ) {
      if (collaborationElement) {
        if (
          collaborationElement.id !==
          "Collaboration_" + identificationValue
        ) {
          modeling.updateProperties(collaborationElement, {
            id: "Collaboration_" + identificationValue,
          });
        }
      }
    }
    if (processElement && processElement.id !== identificationValue) {
      if (processElement.id !== identificationValue) {
        modeling.updateProperties(processElement, {
          id: identificationValue,
        });
      }
    }
  } else {
    console.log("No hay cambios en el diagrama para activar los botones.");
  }
}
const eventBus = bpmnModeler.get("eventBus");

$(".buttons a").click(function (e) {
  if (!$(this).is(".active")) {
    e.preventDefault();
    e.stopPropagation();
  }
});

function handleInputChange() {
  updateButtons();
}
async function getTemplates() {
  try {
    $("#js-drop-zone").hide();
    $("#create-button").prop("disabled", true);
    $("#openTemplatesModal").prop("disabled", true);
    $("#loadingIndicator").show();
    var csrfValue = $("meta[name='_csrf']").attr("content");
    var csrfHeader = $("meta[name='_csrf_header']").attr("content");
    const response = await $.ajax({
      url: `/controlpanel/bpm/bpm-diagram/getTemplates`,
      type: "GET",
      headers: {
        [csrfHeader]: csrfValue,
      },
    });

    templates = response;
    $("#js-drop-zone").show();
    $("#loadingIndicator").hide();
  } catch (err) {
    console.error("Error al obtener datos por ID: ", err);
    $("#create-button").prop("disabled", true);
    $("#save-button").prop("disabled", true);
    $("#js-drop-zone").show();
    $("#loadingIndicator").hide();
  }
}

$(document).ready(async function () {
  try {
    await getTemplates();
    await updateButtons();

    const bpmIdAux = typeof urlId !== "undefined" ? urlId : null;
    const path = window.location.pathname;

    if (bpmIdAux) {
      if (path.includes("/update/") || path.includes("/show/")) {
        $("#identification").prop("disabled", true);
        await fetchDataById(bpmIdAux);
      }
    }
  } catch (er) {
    console.log("error loading", er);
  }
});
bpmnModeler.on("commandStack.changed", (event) => exportArtifacts(event));

$("#bpm-create-diagram").click(function (e) {
  e.stopPropagation();
  e.preventDefault();
  const identificationValue = $("#identification").val();

  if (!identificationValue) {
    toastr.error("Por favor, ingrese un valor para el campo 'identification'.");
    return; // Detener la ejecución si el campo está vacío
  }
  createDiagram();
});

async function createDiagram() {
  try {
    container.removeClass("with-error").addClass("with-diagram");
    bpmnModeler.on("elementTemplates.errors", (event) => {
      const { errors } = event;

      showTemplateErrors(errors);
    });

    bpmnModeler.get("elementTemplatesLoader").setTemplates(templates);
    openDiagram(xmlData);
  } catch (err) {
    container.removeClass("with-diagram").addClass("with-error");

    container.find(".error pre").text(err.message);

    console.error(err);
  }
}
async function fetchDataById(bpmId) {
  try {
    $("#js-drop-zone").hide();
    $("#create-button").prop("disabled", true);

    $("#loadingIndicator").show();
    var csrfValue = $("meta[name='_csrf']").attr("content");
    var csrfHeader = $("meta[name='_csrf_header']").attr("content");
    const response = await $.ajax({
      url: `/controlpanel/api/bpm-diagram/getBpmById/` + bpmId,
      type: "GET",
      headers: {
        [csrfHeader]: csrfValue,
      },
    });
    
    const createTextSpans = document.getElementsByClassName("createText");
    for (const span of createTextSpans) {
      span.innerText = response.identification;
    }
    $("#identification").val(response.identification);
    $("#description").val(response.description);

    openDiagram(response.xmlSchema);
    updateButtons();
  } catch (err) {
    console.error("Error al obtener datos por ID: ", err);
    $("#create-button").prop("disabled", true);
    
    if (err.status === 403) {
      window.location.href = "/controlpanel/403";
      return;
    } else if (err.status === 404) {
      window.location.href = "/controlpanel/404";
      return;
    } else if (!err.ok) {
      window.location.href = "/controlpanel/500";
      return;
    }
  }
}

async function openDiagram(xml) {
  try {
    await bpmnModeler.importXML(xml);
    container.removeClass("with-error").addClass("with-diagram");
    setTimeout(() => {
      $("#js-drop-zone").show();
      $("#create-btn").prop("disabled", true);

      $("#loadingIndicator").hide();
    }, 1000);
    bpmnModeler.on("elementTemplates.errors", (event) => {
      const { errors } = event;

      showTemplateErrors(errors);
    });

    bpmnModeler.get("elementTemplatesLoader").setTemplates(templates);
  } catch (err) {
    container.removeClass("with-diagram").addClass("with-error");

    container.find(".error pre").text(err.message);

    console.error(err);
  }
}

$("#openTemplatesModal").click(function () {
  renderTemplatesModal(templates); // templates ya debería estar cargado
  $("#templatesModal").modal("show");
});
function createServiceTaskTemplate(bpmnModeler, template) {
  try {
    const moddle = bpmnModeler.get("moddle"); // Acceder a moddle para crear elementos BPMN

    if (!template || !template.id || !template.version) {
      throw new Error("El template está incompleto o mal formado.");
    }

    // Crear el objeto "ServiceTask"
    const serviceTask = moddle.create("bpmn:ServiceTask", {
      id: `Activity_${Date.now()}`, // Generar un ID único
      name: template.name, // Nombre de la tarea
      modelerTemplate: template.id, // ID del template
      modelerTemplateVersion: template.version,
      extensionElements: moddle.create("bpmn:ExtensionElements", {
        values: template.properties.map((prop) =>
          moddle.create("camunda:Property", {
            name: prop.name,
            value: prop.value,
          })
        ),
      }),
    });

    console.log(serviceTask);
    return serviceTask;
  } catch (error) {
    console.error("Error al crear el template de la tarea de servicio:", error);
    return null;
  }
}

function addTemplateToCamunda(template) {
  try {
    const modeling = bpmnModeler.get("modeling");
    const canvas = bpmnModeler.get("canvas");

    // Crear el objeto ServiceTask con el template seleccionado
    const serviceTask = createServiceTaskTemplate(bpmnModeler, template);

    if (!serviceTask) {
      console.error("No se pudo crear el ServiceTask.");
      return;
    }

    // Obtener el elemento raíz del diagrama actual
    let rootElement = canvas.getRootElement();

    let realRoot = null;

    // Verificar si hay un colaborador en el diagrama
    if (!rootElement) {
      console.error("No se pudo obtener el rootElement.");
      return;
    }

    if (rootElement.type === "bpmn:Collaboration") {
      // Si hay participantes seleccionados, asignar ese participante
      const selectedParticipant = selectedParticipantHelper;
      realRoot = selectedParticipant || rootElement.children[0]; // Si no hay seleccionado, tomar el primero
    } else {
      realRoot = rootElement;
    }

    // Añadir el shape al canvas asegurando manejo adecuado para Collaboration
    modeling.createShape(
      { type: "bpmn:ServiceTask", businessObject: serviceTask },
      { x: 200, y: 200 }, // Coordenadas iniciales
      realRoot
    );

    console.log(`Template "${template.name}" agregado al editor.`);
  } catch (err) {
    console.error("Error al agregar el template:", err);
  }
}
function sanitizeTemplate(template) {
  return (
    template &&
    typeof template.name === "string" &&
    typeof template.description === "string" &&
    !suspiciousPattern.test(template.name) &&
    !suspiciousPattern.test(template.description)
  );
}
function escapeHtml(text) {
  return text
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#039;");
}

function renderTemplatesModal(templates) {
  // Filtrar elementos no válidos o peligrosos
  templates = templates
    .filter((template) => template !== undefined && template !== null) // Elimina undefined y null
    .flatMap((template) => (Array.isArray(template) ? template : [template])); // Aplana arrays anidados
  //.filter(template => template.showInEditor === true); // Filtra por showInEditor = true

  const container = $("#templatesContainer");
  if (container) container.empty(); // Limpiar contenido anterior

  if (templates.length === 0) {
    // Mostrar mensaje si no hay templates disponibles
    container.append(`
            <div class="no-templates-message text-center">
                <p>${
                  bpmTranslations.noTemplatesAvailable ||
                  "No templates available to display."
                }</p>
            </div>
        `);
    return; // No seguir procesando
  }

  templates.forEach((template) => {
    const name = escapeHtml(template.name || "Unnamed Template"); // Escapar texto
    const description = escapeHtml(
      template.description || "No description available"
    ); // Escapar texto

    const card = $(`
            <div class="col-md-4">
                <div class="card">
                    <h5>${name}</h5>
                    <p title="${description}">
                        ${description}
                    </p>
                    <button class="btn btn-primary btn-sm select-template" data-id="${
                      template.id
                    }">
                        ${bpmTranslations.selectButton || "Select"}
                    </button>
                </div>
            </div>
        `);
    container.append(card);
  });

  // Manejar clic en los botones de selección
  $(".select-template")
    .off("click")
    .click(function () {
      const templateId = $(this).data("id");
      console.log("Clicked template ID:", templateId);
      const selectedTemplate = templates.find((t) => t.id === templateId);
      if (selectedTemplate) {
        addTemplateToCamunda(selectedTemplate);

        $("#templatesModal").modal("hide");
      }
    });
}

function utf8_to_b64(str) {
  return window.btoa(unescape(encodeURIComponent(str)));
}
async function getData(way, isDeploy) {
  try {
    const { xml } = await bpmnModeler.saveXML({ format: true });
    const xmlBase64 = utf8_to_b64(xml);
    const identificationValue = $("#identification").val();
    const descriptionValue = $("#description").val();
    const csrfValue = $("meta[name='_csrf']").attr("content");
    const csrfHeader = $("meta[name='_csrf_header']").attr("content");
    const createUrl = "/controlpanel/api/bpm-diagram/create";
    let requestConfig = {};
    let data = {};
    $("#create-button").attr("disabled", true);
    const path = window.location.pathname;
    const mode = path.includes("/update/") ? "update" : "create";

    if (mode === "update") {
      const finalBpmId = typeof bpmId !== "undefined" ? bpmId : null;
      var currentUrl;
      var lastSlashIndex;
      if (window.location.href.at(-1) === "/") {
        currentUrl = window.location.href.slice(0, -1);
        lastSlashIndex = currentUrl.lastIndexOf("/");
      } else {
        currentUrl = window.location.href;
        lastSlashIndex = currentUrl.lastIndexOf("/");
      }
      var bpmDiagramId = !finalBpmId
        ? currentUrl.substring(lastSlashIndex + 1)
        : finalBpmId;
      const updateUrl = `/controlpanel/api/bpm-diagram/updateBpm/${bpmDiagramId}`;

      requestConfig = {
        url: updateUrl,
        type: "PUT",
        contentType: "application/json",
        data: JSON.stringify({
          xmlSchema: xmlBase64,
          identification: identificationValue,
          description: descriptionValue,
          type: "bpm",
        }),
      };
    } else {
      requestConfig = {
        url: createUrl,
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify({
          xmlSchema: xmlBase64,
          identification: identificationValue,
          description: descriptionValue,
          type: "bpm",
        }),
      };
    }

    return $.ajax({
      ...requestConfig,
      headers: {
        [csrfHeader]: csrfValue,
      },
    })
      .done(function (response) {
        console.log(`Respuesta de la solicitud AJAX (${mode}): `, response);
        console.log(bpmTranslations);
        toastr.success(
          bpmTranslations[mode === "update" ? "updateSuccess" : "createSuccess"]
        );
        $("#save-button").prop("disabled", true);
        if (typeof appId !== "undefined" && appId) {
          setTimeout(() => {
            navigateUrl(`/controlpanel/projects/update/${appId}`);
          }, 1000);
          return response;
        }
        if (!isDeploy) {
          setTimeout(() => {
            navigateUrl("/controlpanel/bpm/list");
          }, 1000);
        }
        return response;
      })
      .fail(async function (xhr, status, error) {
        const errorText = (await !xhr.responseText)
          ? bpmTranslations[mode !== "update" ? "createError" : "updateError"]
          : xhr.responseText;

        $("#create-button").attr("disabled", false);
        console.log(`Error en la solicitud AJAX de ${mode}: `, error);
        toastr.error(errorText);
      });
  } catch (err) {
    console.log("Error happened saving XML: ", err);
  }
}

function zoomIn() {
  const canvas = bpmnModeler.get("canvas");
  const zoomLevel = canvas.zoom() * 1.1;

  canvas.zoom(zoomLevel);
}

function zoomOut() {
  const canvas = bpmnModeler.get("canvas");
  const zoomLevel = canvas.zoom() * 0.9;

  canvas.zoom(zoomLevel);
}

function zoomReset() {
  const canvas = bpmnModeler.get("canvas");
  canvas.zoom("fit-viewport");
}
