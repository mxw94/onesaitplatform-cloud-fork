	var templates = [
{
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Mail Task",
    "id": "com.camunda.example.MailTask",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "label": "Implementation Type",
        "type": "String",
        "value": "com.mycompany.MailTaskImpl",
        "editable": false,
        "binding": {
          "type": "property",
          "name": "camunda:class"
        }
      },
      {
        "label": "Sender",
        "type": "String",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "sender"
        },
        "constraints": {
          "notEmpty": true,
          "pattern": {
            "value": "^[A-z0-9._%+-]+@[A-z0-9.-]+\\.[A-z]{2,}$",
            "message": "Must be a valid email."
          }
        }
      },
      {
        "label": "Receivers",
        "type": "String",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "receivers"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Template",
        "description": "By the way, you can use <a href=\"https://freemarker.apache.org/\">freemarker templates</a> here",
        "value": "Hello ${firstName}!",
        "type": "Text",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "messageBody",
          "scriptFormat": "freemarker"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Result Status",
        "description": "The process variable to which to assign the send result to",
        "value": "mailSendResult",
        "type": "String",
        "binding": {
          "type": "camunda:outputParameter",
          "source": "${ resultStatus }"
        }
      },
      {
        "label": "Send Async?",
        "type": "Boolean",
        "value": true,
        "binding": {
          "type": "property",
          "name": "camunda:asyncBefore"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Mail Task (Groups)",
    "id": "com.camunda.example.MailTask-groups",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "label": "Implementation Type",
        "type": "String",
        "group": "definition",
        "value": "com.mycompany.MailTaskImpl",
        "editable": false,
        "binding": {
          "type": "property",
          "name": "camunda:class"
        }
      },
      {
        "label": "Sender",
        "type": "String",
        "group": "request",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "sender"
        },
        "constraints": {
          "notEmpty": true,
          "pattern": {
            "value": "^[A-z0-9._%+-]+@[A-z0-9.-]+\\.[A-z]{2,}$",
            "message": "Must be a valid email."
          }
        }
      },
      {
        "label": "Receivers",
        "type": "String",
        "group": "request",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "receivers"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Template",
        "description": "By the way, you can use <a href=\"https://freemarker.apache.org/\">freemarker templates</a> here",
        "value": "Hello ${firstName}!",
        "type": "Text",
        "group": "request",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "messageBody",
          "scriptFormat": "freemarker"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Result Status",
        "description": "The process variable to which to assign the send result to",
        "value": "mailSendResult",
        "type": "String",
        "group": "result",
        "binding": {
          "type": "camunda:outputParameter",
          "source": "${ resultStatus }"
        }
      },
      {
        "label": "Send Async?",
        "type": "Boolean",
        "group": "definition",
        "value": true,
        "binding": {
          "type": "property",
          "name": "camunda:asyncBefore"
        }
      }
    ],
    "groups": [
      {
        "id": "definition",
        "label": "Task definition"
      },
      {
        "id": "request",
        "label": "Request payload"
      },
      {
        "id": "result",
        "label": "Result mapping"
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "ConnectorGetTask",
    "id": "my.connector.http.get.Task",
    "appliesTo": [
      "bpmn:Task"
    ],
    "properties": [],
    "scopes": [
      {
        "type": "camunda:Connector",
        "properties": [
          {
            "label": "ConnectorId",
            "type": "String",
            "value": "My Connector HTTP - GET",
            "binding": {
              "type": "property",
              "name": "connectorId"
            }
          },
          {
            "label": "Method",
            "type": "String",
            "value": "GET",
            "binding": {
              "type": "camunda:inputParameter",
              "name": "method"
            }
          },
          {
            "label": "URL",
            "type": "String",
            "value": "https://bpmn.io",
            "binding": {
              "type": "camunda:inputParameter",
              "name": "url"
            }
          },
          {
            "label": "Response",
            "type": "String",
            "value": "wsResponse",
            "binding": {
              "type": "camunda:outputParameter",
              "source": "${S(response)}",
              "scriptFormat": "freemarker"
            }
          }
        ]
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "AsyncAwesomeTask",
    "id": "com.camunda.example.AwesomeTask",
    "appliesTo": [
      "bpmn:Task"
    ],
    "properties": [
      {
        "label": "Are you awesome?",
        "type": "Boolean",
        "value": true,
        "binding": {
          "type": "property",
          "name": "camunda:asyncBefore"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Custom ServiceTask",
    "id": "com.camunda.example.CustomServiceTask",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "label": "Delegate to Call",
        "type": "String",
        "editable": false,
        "value": "com.camunda.example.FooDelegate",
        "binding": {
          "type": "property",
          "name": "camunda:delegateExpression"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Custom ServiceTask (Entries visible)",
    "id": "com.camunda.example.CustomServiceTask-entriesVisible",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "entriesVisible": true,
    "properties": [
      {
        "label": "Delegate to Call",
        "type": "Hidden",
        "value": "com.camunda.example.FooDelegate",
        "binding": {
          "type": "property",
          "name": "camunda:delegateExpression"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "VIP-Order Path",
    "id": "e.com.merce.FastPath",
    "appliesTo": [
      "bpmn:SequenceFlow"
    ],
    "properties": [
      {
        "label": "VIP-Ordering",
        "type": "String",
        "editable": false,
        "value": "${ customer.vip }",
        "binding": {
          "type": "property",
          "name": "conditionExpression"
        }
      },
      {
        "label": "Label",
        "type": "Text",
        "value": "YEY YEA!",
        "binding": {
          "type": "property",
          "name": "name"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "WS Caller Task",
    "id": "com.camunda.example.WsCaller",
    "description": "Requires the user to provide a Web Service URL.",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "label": "Web Service URL",
        "description": "Specify the url of the web service to talk to.",
        "type": "String",
        "binding": {
          "type": "camunda:property",
          "name": "webServiceUrl"
        },
        "constraints": {
          "notEmpty": true,
          "pattern": {
            "value": "^https://.*",
            "message": "Must be https URL."
          }
        }
      },
      {
        "type": "Hidden",
        "value": "com.camunda.example.WsCaller",
        "binding": {
          "type": "property",
          "name": "camunda:class"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Check Invoice Task",
    "id": "com.camunda.example.CheckInvoiceTask",
    "appliesTo": [
      "bpmn:UserTask"
    ],
    "properties": [
      {
        "label": "Candidate Users",
        "description": "Users able to carry out this task",
        "type": "String",
        "value": "Walt, Jeff, Lisa",
        "binding": {
          "type": "property",
          "name": "camunda:candidateUsers"
        },
        "constraints": {
          "notEmpty": true,
          "pattern": {
            "value": "\\s*(\\w+,\\s?)*\\w+\\s*",
            "message": "Use comma separated list of user names"
          }
        }
      },
      {
        "label": "Candidate Groups",
        "description": "Groups able to carry out this task",
        "type": "String",
        "value": "Backoffice",
        "binding": {
          "type": "property",
          "name": "camunda:candidateGroups"
        },
        "constraints": {
          "notEmpty": true,
          "pattern": {
            "value": "\\s*(\\w+,\\s?)*\\w+\\s*",
            "message": "Use comma separated list of group names"
          }
        }
      },
      {
        "label": "Task Priority",
        "type": "Dropdown",
        "value": "50",
        "choices": [
          { "name": "low", "value": "20" },
          { "name": "medium", "value": "50" },
          { "name": "height", "value": "100" }
        ],
        "binding": {
          "type": "property",
          "name": "camunda:priority"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Caller",
    "id": "com.camunda.example.Caller",
    "appliesTo": [
      "bpmn:CallActivity"
    ],
    "properties": [
      {
        "label": "Called Process",
        "type": "String",
        "editable": false,
        "value": "calledProcess",
        "binding": {
          "type": "property",
          "name": "calledElement"
        }
      },
      {
        "label": "Input source variable",
        "type": "String",
        "value": "var_local_1",
        "binding": {
          "type": "camunda:in",
          "target": "var_called_source_1"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Input source variable local scope",
        "type": "String",
        "value": "var_local_2",
        "binding": {
          "type": "camunda:in",
          "target": "var_called_source_2",
          "variables": "local"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Input sourceExpression local scope",
        "type": "String",
        "value": "${ var_local + 2 }",
        "binding": {
          "type": "camunda:in",
          "target": "var_called_expr_1",
          "variables": "local",
          "expression": true
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Output target (source variable)",
        "type": "String",
        "value": "var_called_1",
        "binding": {
          "type": "camunda:out",
          "source": "var_local_source_1"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Output target (source variable local scope)",
        "type": "String",
        "value": "var_called_2",
        "binding": {
          "type": "camunda:out",
          "source": "var_local_source_2",
          "variables": "local"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Input sourceExpression",
        "type": "String",
        "value": "${ expr_local }",
        "binding": {
          "type": "camunda:in",
          "target": "var_called_expr_2",
          "expression": true
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Output target (sourceExpression)",
        "type": "String",
        "value": "var_local_expr_1",
        "binding": {
          "type": "camunda:out",
          "sourceExpression": "${ expr_called_1 }"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Output target (sourceExpression local scope)",
        "type": "String",
        "value": "var_local_expr_2",
        "binding": {
          "type": "camunda:out",
          "sourceExpression": "${ expr_called_2 }",
          "variables": "local"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Input business key",
        "description": "Provide the expression retrieving the business key.",
        "type": "String",
        "value": "${ execution.processBusinessKey }",
        "binding": {
          "type": "camunda:in:businessKey"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Caller All IO",
    "id": "com.camunda.example.CallerAllIO",
    "appliesTo": [
      "bpmn:CallActivity"
    ],
    "properties": [
      {
        "label": "Called Process",
        "type": "String",
        "editable": false,
        "value": "calledProcess",
        "binding": {
          "type": "property",
          "name": "calledElement"
        }
      },
      {
        "label": "Input all",
        "type": "Hidden",
        "binding": {
          "type": "camunda:in",
          "variables": "all"
        }
      },
      {
        "label": "Output all",
        "type": "Hidden",
        "binding": {
          "type": "camunda:out",
          "variables": "all"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Caller All IO Local",
    "id": "com.camunda.example.CallerAllIOLocal",
    "appliesTo": [
      "bpmn:CallActivity"
    ],
    "properties": [
      {
        "label": "Called Process",
        "type": "String",
        "editable": false,
        "value": "calledProcess",
        "binding": {
          "type": "property",
          "name": "calledElement"
        }
      },
      {
        "label": "Input all local",
        "type": "Hidden",
        "binding": {
          "type": "camunda:in",
          "variables": "local"
        }
      },
      {
        "label": "Output all local",
        "type": "Hidden",
        "binding": {
          "type": "camunda:out",
          "variables": "local"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Execution Listener",
    "id": "com.camunda.example.ExecutionListener",
    "appliesTo": [
      "bpmn:Activity",
      "bpmn:Event",
      "bpmn:Gateway"
    ],
    "properties": [
      {
        "value": "println execution.eventName",
        "type": "Hidden",
        "binding": {
          "type": "camunda:executionListener",
          "event": "start",
          "scriptFormat": "groovy"
        }
      },
      {
        "value": "println end",
        "type": "Hidden",
        "binding": {
          "type": "camunda:executionListener",
          "event": "end",
          "scriptFormat": "groovy"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Field Injections",
    "id": "com.camunda.example.FieldInjections",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "label": "Field Injection String",
        "type": "String",
        "value": "My Field Injection Value",
        "binding": {
          "type": "camunda:field",
          "name": "fieldInjectionString",
          "expression": false
        }
      },
      {
        "label": "Field Injection Expression",
        "type": "String",
        "value": "${fieldInjectionExpression}",
        "binding": {
          "type": "camunda:field",
          "name": "fieldInjectionExpression",
          "expression": true
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Default Rendering",
    "id": "com.camunda.example.DefaultRendering",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "label": "Input Parameter",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "processVar"
        }
      },
      {
        "label": "Output Parameter",
        "binding": {
          "type": "camunda:outputParameter",
          "source": "outputParam"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "External Service Task (with Errors)",
    "id": "com.camunda.example.ExternalServiceTaskWithErrors",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "binding": {
          "name": "camunda:type",
          "type": "property"
        },
        "type": "Hidden",
        "value": "external"
      },
      {
        "binding": {
          "name": "camunda:topic",
          "type": "property"
        },
        "label": "External Task Topic",
        "type": "String",
        "value": "task-topic"
      },
      {
        "value": "expression-value",
        "label": "Error Expression",
        "type": "String",
        "binding": {
          "type": "camunda:errorEventDefinition",
          "errorRef": "Error_1"
        }
      }
    ],
    "scopes": [
      {
        "type": "bpmn:Error",
        "id": "Error_1",
        "properties": [
          {
            "value": "error-code",
            "label": "Error Code",
            "binding": {
              "type": "property",
              "name": "errorCode"
            }
          },
          {
            "value": "error-message",
            "label": "Error Message",
            "binding": {
              "type": "property",
              "name": "camunda:errorMessage"
            }
          },
          {
            "value": "error-name",
            "label": "Error Name",
            "binding": {
              "type": "property",
              "name": "name"
            }
          }
        ]
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Default Errors Rendering",
    "id": "com.camunda.example.DefaultErrorsRendering",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "type": "Hidden",
        "value": "external",
        "binding": {
          "type": "property",
          "name": "camunda:type"
        }
      },
      {
        "value": "${true}",
        "binding": {
          "type": "camunda:errorEventDefinition",
          "errorRef": "error-1"
        }
      }
    ],
    "scopes": [
      {
        "type": "bpmn:Error",
        "id": "error-1",
        "properties": [
          {
            "type": "Hidden",
            "value": "500",
            "binding": {
              "type": "property",
              "name": "errorCode"
            }
          },
          {
            "type": "Hidden",
            "value": "an example error",
            "binding": {
              "type": "property",
              "name": "camunda:errorMessage"
            }
          },
          {
            "type": "Hidden",
            "value": "myError",
            "binding": {
              "type": "property",
              "name": "name"
            }
          }
        ]
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Element Type",
    "id": "com.camunda.example.ElementType",
    "description": "An example element template that changes the element type.",
    "appliesTo": [
      "bpmn:Task"
    ],
    "elementType": {
      "value": "bpmn:ServiceTask"
    },
    "documentationRef": "https://docs.camunda.io/docs/components/modeler/desktop-modeler/element-templates/defining-templates/",
    "properties": [
      {
        "type": "Hidden",
        "value": "Change element type",
        "binding": {
          "type": "property",
          "name": "name"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Documentation URL",
    "id": "com.camunda.example.DocumentationRef",
    "description": "An example element template with documentation URL.",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "documentationRef": "https://docs.camunda.io/docs/components/modeler/desktop-modeler/element-templates/",
    "properties": [
      {
        "type": "Hidden",
        "value": "With documentationRef",
        "binding": {
          "type": "property",
          "name": "name"
        }
      }
    ]
  },
  {
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "description": "foo",
    "id": "16319b98-513f-400e-b596-2944c7530d6c",
    "metadata": {
      "catalogOrganizationId": "b810760f-167f-4b54-bd30-37cafcfdd08e",
      "created": 1616669450772,
      "tags": [
        "Walts Templates"
      ],
      "templateVersionId": "5e48cd6b-b4d3-419d-8e1a-d11dee88d400",
      "updated": 1616669450772
    },
    "name": "New RPA template",
    "properties": [
      {
        "binding": {
          "name": "bot",
          "type": "camunda:property"
        },
        "editable": false,
        "label": "UiPath Package Name",
        "type": "String",
        "value": "foo"
      },
      {
        "binding": {
          "name": "camunda:asyncAfter",
          "type": "property"
        },
        "type": "Hidden",
        "value": "true"
      },
      {
        "binding": {
          "name": "camunda:type",
          "type": "property"
        },
        "type": "Hidden",
        "value": "external"
      },
      {
        "binding": {
          "name": "camunda:topic",
          "type": "property"
        },
        "type": "Hidden",
        "value": "uipath"
      },
      {
        "binding": {
          "name": "foo",
          "type": "camunda:inputParameter"
        },
        "description": "<Description of the IN argument, e.g. expected format of the value>",
        "label": "foo",
        "value": "${foo}"
      },
      {
        "binding": {
          "source": "${bar}",
          "type": "camunda:outputParameter"
        },
        "description": "<Description of the OUT argument, e.g. format of the returned value>",
        "label": "bar",
        "value": "bar"
      },
      {
        "binding": {
          "errorRef": "fd47d07f-8060-4b2d-b536-dc3ae15cfa19",
          "type": "camunda:errorEventDefinition"
        },
        "label": "my-error",
        "value": "${true}"
      }
    ],
    "scopes": [
      {
        "id": "fd47d07f-8060-4b2d-b536-dc3ae15cfa19",
        "properties": [
          {
            "binding": {
              "name": "errorCode",
              "type": "property"
            },
            "label": "Error Code",
            "type": "Hidden",
            "value": "500"
          },
          {
            "binding": {
              "name": "camunda:errorMessage",
              "type": "property"
            },
            "label": "Error Message",
            "type": "Hidden",
            "value": "custom error thrown"
          },
          {
            "binding": {
              "name": "name",
              "type": "property"
            },
            "label": "Error Name",
            "type": "Hidden",
            "value": "my-error"
          }
        ],
        "type": "bpmn:Error"
      }
    ],
    "version": 1616669450772
  },
  {
    "name": "RPA Template v2",
    "description": "Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet",
    "id": "0a7096fb-47e8-4b4c-9da0-ecaee7af225e",
    "appliesTo": [
        "bpmn:ServiceTask",
        "bpmn:StartEvent"
    ],
    "properties": [
      {
        "label": "Name",
        "type": "String",
        "editable": false,
        "value": "Bar",
        "binding": {
          "type": "property",
          "name": "name"
        }
      }
    ],
    "version": 946771200000,
    "metadata": {
        "templateVersionId": "c74fee95-b75d-4d80-aa7d-c153dcc90cb8",
        "catalogOrganizationId": "82527756-ffbe-46bf-a27b-f12880878e77",
        "created": 946771200000,
        "updated": 946771200000,
        "tags": [
            "Walt's Catalog"
        ]
    }
  },
  {
      "name": "RPA Template v1",
      "description": "At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua.",
      "id": "0a7096fb-47e8-4b4c-9da0-ecaee7af225e",
      "appliesTo": [
          "bpmn:ServiceTask"
      ],
      "properties": [
        {
          "label": "Name",
          "type": "String",
          "editable": false,
          "value": "Foo",
          "binding": {
            "type": "property",
            "name": "name"
          }
        }
      ],
      "version": 946684800000,
      "metadata": {
          "templateVersionId": "df7d377e-e543-4d08-abd1-7014151b668f",
          "catalogOrganizationId": "82527756-ffbe-46bf-a27b-f12880878e77",
          "created": 946684800000,
          "updated": 946684800000,
          "tags": [
              "Walt's Catalog"
          ]
      }
  },
   {
    "name": "xss task",
    "id": "com.camunda.example.xss",
    "appliesTo": [
      "bpmn:Task"
    ],
    "properties": [
      {
        "label": "\"><img height=100 width=100 src='data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCA5NjAg%0D%0AOTYwIj48cGF0aCBmaWxsPSIjZmZmIiBkPSJNOTYwIDYwdjgzOWMwIDMzLTI3IDYxLTYwIDYxSDYw%0D%0AYy0zMyAwLTYwLTI3LTYwLTYwVjYwQzAgMjcgMjcgMCA2MCAwaDgzOWMzNCAwIDYxIDI3IDYxIDYw%0D%0AeiIvPjxwYXRoIGZpbGw9IiM1MmI0MTUiIGQ9Ik0yMTcgNTQ4YTIwNSAyMDUgMCAwIDAtMTQ0IDU4%0D%0AIDIwMiAyMDIgMCAwIDAtNCAyODYgMjAyIDIwMiAwIDAgMCAyODUgMyAyMDAgMjAwIDAgMCAwIDQ4%0D%0ALTIxOSAyMDMgMjAzIDAgMCAwLTE4NS0xMjh6TTc1MiA2YTIwNiAyMDYgMCAwIDAtMTkyIDI4NSAy%0D%0AMDYgMjA2IDAgMCAwIDI2OSAxMTEgMjA3IDIwNyAwIDAgMCAxMTEtMjYwQTIwNCAyMDQgMCAwIDAg%0D%0ANzUyIDZ6TTYyIDBBNjIgNjIgMCAwIDAgMCA2MnYzOThsNjAgNDZhMjU5IDI1OSAwIDAgMSA4OS0z%0D%0ANmM1LTI4IDEwLTU3IDE0LTg1bDk5IDIgMTIgODVhMjQ2IDI0NiAwIDAgMSA4OCAzOGw3MC01MiA2%0D%0AOSA3MS01MiA2OGMxNyAzMCAyOSA1OCAzNSA5MGw4NiAxNC0yIDEwMC04NiAxMmEyNDAgMjQwIDAg%0D%0AMCAxLTM4IDg5bDQzIDU4aDQxM2MzNyAwIDYwLTI3IDYwLTYxVjQwN2EyMjAgMjIwIDAgMCAxLTQ0%0D%0AIDQwbDIxIDg1LTkzIDM5LTQ1LTc2YTI1OCAyNTggMCAwIDEtOTggMWwtNDUgNzYtOTQtMzkgMjIt%0D%0AODVhMjk4IDI5OCAwIDAgMS03MC02OWwtODYgMjItMzgtOTQgNzYtNDVhMjU4IDI1OCAwIDAgMS0x%0D%0ALTk4bC03Ni00NSA0MC05NCA4NSAyMmEyNzEgMjcxIDAgMCAxIDQxLTQ3eiIvPjwvc3ZnPg=='>",
        "description": "[CLICK ME!](javascript:alert(1))",
        "type": "String",
        "value": "\"><img height=100 width=100 src='data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCA5NjAg%0D%0AOTYwIj48cGF0aCBmaWxsPSIjZmZmIiBkPSJNOTYwIDYwdjgzOWMwIDMzLTI3IDYxLTYwIDYxSDYw%0D%0AYy0zMyAwLTYwLTI3LTYwLTYwVjYwQzAgMjcgMjcgMCA2MCAwaDgzOWMzNCAwIDYxIDI3IDYxIDYw%0D%0AeiIvPjxwYXRoIGZpbGw9IiM1MmI0MTUiIGQ9Ik0yMTcgNTQ4YTIwNSAyMDUgMCAwIDAtMTQ0IDU4%0D%0AIDIwMiAyMDIgMCAwIDAtNCAyODYgMjAyIDIwMiAwIDAgMCAyODUgMyAyMDAgMjAwIDAgMCAwIDQ4%0D%0ALTIxOSAyMDMgMjAzIDAgMCAwLTE4NS0xMjh6TTc1MiA2YTIwNiAyMDYgMCAwIDAtMTkyIDI4NSAy%0D%0AMDYgMjA2IDAgMCAwIDI2OSAxMTEgMjA3IDIwNyAwIDAgMCAxMTEtMjYwQTIwNCAyMDQgMCAwIDAg%0D%0ANzUyIDZ6TTYyIDBBNjIgNjIgMCAwIDAgMCA2MnYzOThsNjAgNDZhMjU5IDI1OSAwIDAgMSA4OS0z%0D%0ANmM1LTI4IDEwLTU3IDE0LTg1bDk5IDIgMTIgODVhMjQ2IDI0NiAwIDAgMSA4OCAzOGw3MC01MiA2%0D%0AOSA3MS01MiA2OGMxNyAzMCAyOSA1OCAzNSA5MGw4NiAxNC0yIDEwMC04NiAxMmEyNDAgMjQwIDAg%0D%0AMCAxLTM4IDg5bDQzIDU4aDQxM2MzNyAwIDYwLTI3IDYwLTYxVjQwN2EyMjAgMjIwIDAgMCAxLTQ0%0D%0AIDQwbDIxIDg1LTkzIDM5LTQ1LTc2YTI1OCAyNTggMCAwIDEtOTggMWwtNDUgNzYtOTQtMzkgMjIt%0D%0AODVhMjk4IDI5OCAwIDAgMS03MC02OWwtODYgMjItMzgtOTQgNzYtNDVhMjU4IDI1OCAwIDAgMS0x%0D%0ALTk4bC03Ni00NSA0MC05NCA4NSAyMmEyNzEgMjcxIDAgMCAxIDQxLTQ3eiIvPjwvc3ZnPg=='>",
        "binding": {
          "type": "camunda:outputParameter",
          "source": "${ source }"
        }
      }
    ]
  },
  {
    "name": "\"><img src=1 onerror=alert(1)>",
    "id": "com.camunda.example.xss.img",
    "appliesTo": [
      "bpmn:StartEvent"
    ],
    "properties": [
      {
        "label": "\"><img src=1 onerror=alert(1)>",
        "description": "\"><img height=100 width=100 src='data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCA5NjAg%0D%0AOTYwIj48cGF0aCBmaWxsPSIjZmZmIiBkPSJNOTYwIDYwdjgzOWMwIDMzLTI3IDYxLTYwIDYxSDYw%0D%0AYy0zMyAwLTYwLTI3LTYwLTYwVjYwQzAgMjcgMjcgMCA2MCAwaDgzOWMzNCAwIDYxIDI3IDYxIDYw%0D%0AeiIvPjxwYXRoIGZpbGw9IiM1MmI0MTUiIGQ9Ik0yMTcgNTQ4YTIwNSAyMDUgMCAwIDAtMTQ0IDU4%0D%0AIDIwMiAyMDIgMCAwIDAtNCAyODYgMjAyIDIwMiAwIDAgMCAyODUgMyAyMDAgMjAwIDAgMCAwIDQ4%0D%0ALTIxOSAyMDMgMjAzIDAgMCAwLTE4NS0xMjh6TTc1MiA2YTIwNiAyMDYgMCAwIDAtMTkyIDI4NSAy%0D%0AMDYgMjA2IDAgMCAwIDI2OSAxMTEgMjA3IDIwNyAwIDAgMCAxMTEtMjYwQTIwNCAyMDQgMCAwIDAg%0D%0ANzUyIDZ6TTYyIDBBNjIgNjIgMCAwIDAgMCA2MnYzOThsNjAgNDZhMjU5IDI1OSAwIDAgMSA4OS0z%0D%0ANmM1LTI4IDEwLTU3IDE0LTg1bDk5IDIgMTIgODVhMjQ2IDI0NiAwIDAgMSA4OCAzOGw3MC01MiA2%0D%0AOSA3MS01MiA2OGMxNyAzMCAyOSA1OCAzNSA5MGw4NiAxNC0yIDEwMC04NiAxMmEyNDAgMjQwIDAg%0D%0AMCAxLTM4IDg5bDQzIDU4aDQxM2MzNyAwIDYwLTI3IDYwLTYxVjQwN2EyMjAgMjIwIDAgMCAxLTQ0%0D%0AIDQwbDIxIDg1LTkzIDM5LTQ1LTc2YTI1OCAyNTggMCAwIDEtOTggMWwtNDUgNzYtOTQtMzkgMjIt%0D%0AODVhMjk4IDI5OCAwIDAgMS03MC02OWwtODYgMjItMzgtOTQgNzYtNDVhMjU4IDI1OCAwIDAgMS0x%0D%0ALTk4bC03Ni00NSA0MC05NCA4NSAyMmEyNzEgMjcxIDAgMCAxIDQxLTQ3eiIvPjwvc3ZnPg=='>",
        "type": "String",
        "value": "\"><img height=100 width=100 src='data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCA5NjAg%0D%0AOTYwIj48cGF0aCBmaWxsPSIjZmZmIiBkPSJNOTYwIDYwdjgzOWMwIDMzLTI3IDYxLTYwIDYxSDYw%0D%0AYy0zMyAwLTYwLTI3LTYwLTYwVjYwQzAgMjcgMjcgMCA2MCAwaDgzOWMzNCAwIDYxIDI3IDYxIDYw%0D%0AeiIvPjxwYXRoIGZpbGw9IiM1MmI0MTUiIGQ9Ik0yMTcgNTQ4YTIwNSAyMDUgMCAwIDAtMTQ0IDU4%0D%0AIDIwMiAyMDIgMCAwIDAtNCAyODYgMjAyIDIwMiAwIDAgMCAyODUgMyAyMDAgMjAwIDAgMCAwIDQ4%0D%0ALTIxOSAyMDMgMjAzIDAgMCAwLTE4NS0xMjh6TTc1MiA2YTIwNiAyMDYgMCAwIDAtMTkyIDI4NSAy%0D%0AMDYgMjA2IDAgMCAwIDI2OSAxMTEgMjA3IDIwNyAwIDAgMCAxMTEtMjYwQTIwNCAyMDQgMCAwIDAg%0D%0ANzUyIDZ6TTYyIDBBNjIgNjIgMCAwIDAgMCA2MnYzOThsNjAgNDZhMjU5IDI1OSAwIDAgMSA4OS0z%0D%0ANmM1LTI4IDEwLTU3IDE0LTg1bDk5IDIgMTIgODVhMjQ2IDI0NiAwIDAgMSA4OCAzOGw3MC01MiA2%0D%0AOSA3MS01MiA2OGMxNyAzMCAyOSA1OCAzNSA5MGw4NiAxNC0yIDEwMC04NiAxMmEyNDAgMjQwIDAg%0D%0AMCAxLTM4IDg5bDQzIDU4aDQxM2MzNyAwIDYwLTI3IDYwLTYxVjQwN2EyMjAgMjIwIDAgMCAxLTQ0%0D%0AIDQwbDIxIDg1LTkzIDM5LTQ1LTc2YTI1OCAyNTggMCAwIDEtOTggMWwtNDUgNzYtOTQtMzkgMjIt%0D%0AODVhMjk4IDI5OCAwIDAgMS03MC02OWwtODYgMjItMzgtOTQgNzYtNDVhMjU4IDI1OCAwIDAgMS0x%0D%0ALTk4bC03Ni00NSA0MC05NCA4NSAyMmEyNzEgMjcxIDAgMCAxIDQxLTQ3eiIvPjwvc3ZnPg=='>",
        "binding": {
          "type": "camunda:outputParameter",
          "source": "${ source }"
        }
      }
    ]
  },
  [
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Mail Task",
    "id": "com.camunda.example.MailTask",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "label": "Implementation Type",
        "type": "String",
        "value": "com.mycompany.MailTaskImpl",
        "editable": false,
        "binding": {
          "type": "property",
          "name": "camunda:class"
        }
      },
      {
        "label": "Sender",
        "type": "String",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "sender"
        },
        "constraints": {
          "notEmpty": true,
          "pattern": {
            "value": "^[A-z0-9._%+-]+@[A-z0-9.-]+\\.[A-z]{2,}$",
            "message": "Must be a valid email."
          }
        }
      },
      {
        "label": "Receivers",
        "type": "String",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "receivers"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Template",
        "description": "By the way, you can use <a href=\"https://freemarker.apache.org/\">freemarker templates</a> here",
        "value": "Hello ${firstName}!",
        "type": "Text",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "messageBody",
          "scriptFormat": "freemarker"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Result Status",
        "description": "The process variable to which to assign the send result to",
        "value": "mailSendResult",
        "type": "String",
        "binding": {
          "type": "camunda:outputParameter",
          "source": "${ resultStatus }"
        }
      },
      {
        "label": "Send Async?",
        "type": "Boolean",
        "value": true,
        "binding": {
          "type": "property",
          "name": "camunda:asyncBefore"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Mail Task (Groups)",
    "id": "com.camunda.example.MailTask-groups",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "label": "Implementation Type",
        "type": "String",
        "group": "definition",
        "value": "com.mycompany.MailTaskImpl",
        "editable": false,
        "binding": {
          "type": "property",
          "name": "camunda:class"
        }
      },
      {
        "label": "Sender",
        "type": "String",
        "group": "request",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "sender"
        },
        "constraints": {
          "notEmpty": true,
          "pattern": {
            "value": "^[A-z0-9._%+-]+@[A-z0-9.-]+\\.[A-z]{2,}$",
            "message": "Must be a valid email."
          }
        }
      },
      {
        "label": "Receivers",
        "type": "String",
        "group": "request",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "receivers"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Template",
        "description": "By the way, you can use <a href=\"https://freemarker.apache.org/\">freemarker templates</a> here",
        "value": "Hello ${firstName}!",
        "type": "Text",
        "group": "request",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "messageBody",
          "scriptFormat": "freemarker"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Result Status",
        "description": "The process variable to which to assign the send result to",
        "value": "mailSendResult",
        "type": "String",
        "group": "result",
        "binding": {
          "type": "camunda:outputParameter",
          "source": "${ resultStatus }"
        }
      },
      {
        "label": "Send Async?",
        "type": "Boolean",
        "group": "definition",
        "value": true,
        "binding": {
          "type": "property",
          "name": "camunda:asyncBefore"
        }
      }
    ],
    "groups": [
      {
        "id": "definition",
        "label": "Task definition"
      },
      {
        "id": "request",
        "label": "Request payload"
      },
      {
        "id": "result",
        "label": "Result mapping"
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "ConnectorGetTask",
    "id": "my.connector.http.get.Task",
    "appliesTo": [
      "bpmn:Task"
    ],
    "properties": [],
    "scopes": [
      {
        "type": "camunda:Connector",
        "properties": [
          {
            "label": "ConnectorId",
            "type": "String",
            "value": "My Connector HTTP - GET",
            "binding": {
              "type": "property",
              "name": "connectorId"
            }
          },
          {
            "label": "Method",
            "type": "String",
            "value": "GET",
            "binding": {
              "type": "camunda:inputParameter",
              "name": "method"
            }
          },
          {
            "label": "URL",
            "type": "String",
            "value": "https://bpmn.io",
            "binding": {
              "type": "camunda:inputParameter",
              "name": "url"
            }
          },
          {
            "label": "Response",
            "type": "String",
            "value": "wsResponse",
            "binding": {
              "type": "camunda:outputParameter",
              "source": "${S(response)}",
              "scriptFormat": "freemarker"
            }
          }
        ]
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "AsyncAwesomeTask",
    "id": "com.camunda.example.AwesomeTask",
    "appliesTo": [
      "bpmn:Task"
    ],
    "properties": [
      {
        "label": "Are you awesome?",
        "type": "Boolean",
        "value": true,
        "binding": {
          "type": "property",
          "name": "camunda:asyncBefore"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Custom ServiceTask",
    "id": "com.camunda.example.CustomServiceTask",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "label": "Delegate to Call",
        "type": "String",
        "editable": false,
        "value": "com.camunda.example.FooDelegate",
        "binding": {
          "type": "property",
          "name": "camunda:delegateExpression"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Custom ServiceTask (Entries visible)",
    "id": "com.camunda.example.CustomServiceTask-entriesVisible",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "entriesVisible": true,
    "properties": [
      {
        "label": "Delegate to Call",
        "type": "Hidden",
        "value": "com.camunda.example.FooDelegate",
        "binding": {
          "type": "property",
          "name": "camunda:delegateExpression"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "VIP-Order Path",
    "id": "e.com.merce.FastPath",
    "appliesTo": [
      "bpmn:SequenceFlow"
    ],
    "properties": [
      {
        "label": "VIP-Ordering",
        "type": "String",
        "editable": false,
        "value": "${ customer.vip }",
        "binding": {
          "type": "property",
          "name": "conditionExpression"
        }
      },
      {
        "label": "Label",
        "type": "Text",
        "value": "YEY YEA!",
        "binding": {
          "type": "property",
          "name": "name"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "WS Caller Task",
    "id": "com.camunda.example.WsCaller",
    "description": "Requires the user to provide a Web Service URL.",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "label": "Web Service URL",
        "description": "Specify the url of the web service to talk to.",
        "type": "String",
        "binding": {
          "type": "camunda:property",
          "name": "webServiceUrl"
        },
        "constraints": {
          "notEmpty": true,
          "pattern": {
            "value": "^https://.*",
            "message": "Must be https URL."
          }
        }
      },
      {
        "type": "Hidden",
        "value": "com.camunda.example.WsCaller",
        "binding": {
          "type": "property",
          "name": "camunda:class"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Check Invoice Task",
    "id": "com.camunda.example.CheckInvoiceTask",
    "appliesTo": [
      "bpmn:UserTask"
    ],
    "properties": [
      {
        "label": "Candidate Users",
        "description": "Users able to carry out this task",
        "type": "String",
        "value": "Walt, Jeff, Lisa",
        "binding": {
          "type": "property",
          "name": "camunda:candidateUsers"
        },
        "constraints": {
          "notEmpty": true,
          "pattern": {
            "value": "\\s*(\\w+,\\s?)*\\w+\\s*",
            "message": "Use comma separated list of user names"
          }
        }
      },
      {
        "label": "Candidate Groups",
        "description": "Groups able to carry out this task",
        "type": "String",
        "value": "Backoffice",
        "binding": {
          "type": "property",
          "name": "camunda:candidateGroups"
        },
        "constraints": {
          "notEmpty": true,
          "pattern": {
            "value": "\\s*(\\w+,\\s?)*\\w+\\s*",
            "message": "Use comma separated list of group names"
          }
        }
      },
      {
        "label": "Task Priority",
        "type": "Dropdown",
        "value": "50",
        "choices": [
          { "name": "low", "value": "20" },
          { "name": "medium", "value": "50" },
          { "name": "height", "value": "100" }
        ],
        "binding": {
          "type": "property",
          "name": "camunda:priority"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Caller",
    "id": "com.camunda.example.Caller",
    "appliesTo": [
      "bpmn:CallActivity"
    ],
    "properties": [
      {
        "label": "Called Process",
        "type": "String",
        "editable": false,
        "value": "calledProcess",
        "binding": {
          "type": "property",
          "name": "calledElement"
        }
      },
      {
        "label": "Input source variable",
        "type": "String",
        "value": "var_local_1",
        "binding": {
          "type": "camunda:in",
          "target": "var_called_source_1"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Input source variable local scope",
        "type": "String",
        "value": "var_local_2",
        "binding": {
          "type": "camunda:in",
          "target": "var_called_source_2",
          "variables": "local"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Input sourceExpression local scope",
        "type": "String",
        "value": "${ var_local + 2 }",
        "binding": {
          "type": "camunda:in",
          "target": "var_called_expr_1",
          "variables": "local",
          "expression": true
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Output target (source variable)",
        "type": "String",
        "value": "var_called_1",
        "binding": {
          "type": "camunda:out",
          "source": "var_local_source_1"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Output target (source variable local scope)",
        "type": "String",
        "value": "var_called_2",
        "binding": {
          "type": "camunda:out",
          "source": "var_local_source_2",
          "variables": "local"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Input sourceExpression",
        "type": "String",
        "value": "${ expr_local }",
        "binding": {
          "type": "camunda:in",
          "target": "var_called_expr_2",
          "expression": true
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Output target (sourceExpression)",
        "type": "String",
        "value": "var_local_expr_1",
        "binding": {
          "type": "camunda:out",
          "sourceExpression": "${ expr_called_1 }"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Output target (sourceExpression local scope)",
        "type": "String",
        "value": "var_local_expr_2",
        "binding": {
          "type": "camunda:out",
          "sourceExpression": "${ expr_called_2 }",
          "variables": "local"
        },
        "constraints": {
          "notEmpty": true
        }
      },
      {
        "label": "Input business key",
        "description": "Provide the expression retrieving the business key.",
        "type": "String",
        "value": "${ execution.processBusinessKey }",
        "binding": {
          "type": "camunda:in:businessKey"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Caller All IO",
    "id": "com.camunda.example.CallerAllIO",
    "appliesTo": [
      "bpmn:CallActivity"
    ],
    "properties": [
      {
        "label": "Called Process",
        "type": "String",
        "editable": false,
        "value": "calledProcess",
        "binding": {
          "type": "property",
          "name": "calledElement"
        }
      },
      {
        "label": "Input all",
        "type": "Hidden",
        "binding": {
          "type": "camunda:in",
          "variables": "all"
        }
      },
      {
        "label": "Output all",
        "type": "Hidden",
        "binding": {
          "type": "camunda:out",
          "variables": "all"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Caller All IO Local",
    "id": "com.camunda.example.CallerAllIOLocal",
    "appliesTo": [
      "bpmn:CallActivity"
    ],
    "properties": [
      {
        "label": "Called Process",
        "type": "String",
        "editable": false,
        "value": "calledProcess",
        "binding": {
          "type": "property",
          "name": "calledElement"
        }
      },
      {
        "label": "Input all local",
        "type": "Hidden",
        "binding": {
          "type": "camunda:in",
          "variables": "local"
        }
      },
      {
        "label": "Output all local",
        "type": "Hidden",
        "binding": {
          "type": "camunda:out",
          "variables": "local"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Execution Listener",
    "id": "com.camunda.example.ExecutionListener",
    "appliesTo": [
      "bpmn:Activity",
      "bpmn:Event",
      "bpmn:Gateway"
    ],
    "properties": [
      {
        "value": "println execution.eventName",
        "type": "Hidden",
        "binding": {
          "type": "camunda:executionListener",
          "event": "start",
          "scriptFormat": "groovy"
        }
      },
      {
        "value": "println end",
        "type": "Hidden",
        "binding": {
          "type": "camunda:executionListener",
          "event": "end",
          "scriptFormat": "groovy"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Field Injections",
    "id": "com.camunda.example.FieldInjections",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "label": "Field Injection String",
        "type": "String",
        "value": "My Field Injection Value",
        "binding": {
          "type": "camunda:field",
          "name": "fieldInjectionString",
          "expression": false
        }
      },
      {
        "label": "Field Injection Expression",
        "type": "String",
        "value": "${fieldInjectionExpression}",
        "binding": {
          "type": "camunda:field",
          "name": "fieldInjectionExpression",
          "expression": true
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Default Rendering",
    "id": "com.camunda.example.DefaultRendering",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "label": "Input Parameter",
        "binding": {
          "type": "camunda:inputParameter",
          "name": "processVar"
        }
      },
      {
        "label": "Output Parameter",
        "binding": {
          "type": "camunda:outputParameter",
          "source": "outputParam"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "External Service Task (with Errors)",
    "id": "com.camunda.example.ExternalServiceTaskWithErrors",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "binding": {
          "name": "camunda:type",
          "type": "property"
        },
        "type": "Hidden",
        "value": "external"
      },
      {
        "binding": {
          "name": "camunda:topic",
          "type": "property"
        },
        "label": "External Task Topic",
        "type": "String",
        "value": "task-topic"
      },
      {
        "value": "expression-value",
        "label": "Error Expression",
        "type": "String",
        "binding": {
          "type": "camunda:errorEventDefinition",
          "errorRef": "Error_1"
        }
      }
    ],
    "scopes": [
      {
        "type": "bpmn:Error",
        "id": "Error_1",
        "properties": [
          {
            "value": "error-code",
            "label": "Error Code",
            "binding": {
              "type": "property",
              "name": "errorCode"
            }
          },
          {
            "value": "error-message",
            "label": "Error Message",
            "binding": {
              "type": "property",
              "name": "camunda:errorMessage"
            }
          },
          {
            "value": "error-name",
            "label": "Error Name",
            "binding": {
              "type": "property",
              "name": "name"
            }
          }
        ]
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Default Errors Rendering",
    "id": "com.camunda.example.DefaultErrorsRendering",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "properties": [
      {
        "type": "Hidden",
        "value": "external",
        "binding": {
          "type": "property",
          "name": "camunda:type"
        }
      },
      {
        "value": "${true}",
        "binding": {
          "type": "camunda:errorEventDefinition",
          "errorRef": "error-1"
        }
      }
    ],
    "scopes": [
      {
        "type": "bpmn:Error",
        "id": "error-1",
        "properties": [
          {
            "type": "Hidden",
            "value": "500",
            "binding": {
              "type": "property",
              "name": "errorCode"
            }
          },
          {
            "type": "Hidden",
            "value": "an example error",
            "binding": {
              "type": "property",
              "name": "camunda:errorMessage"
            }
          },
          {
            "type": "Hidden",
            "value": "myError",
            "binding": {
              "type": "property",
              "name": "name"
            }
          }
        ]
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Element Type",
    "id": "com.camunda.example.ElementType",
    "description": "An example element template that changes the element type.",
    "appliesTo": [
      "bpmn:Task"
    ],
    "elementType": {
      "value": "bpmn:ServiceTask"
    },
    "documentationRef": "https://docs.camunda.io/docs/components/modeler/desktop-modeler/element-templates/defining-templates/",
    "properties": [
      {
        "type": "Hidden",
        "value": "Change element type",
        "binding": {
          "type": "property",
          "name": "name"
        }
      }
    ]
  },
  {
    "$schema": "https://unpkg.com/@camunda/element-templates-json-schema/resources/schema.json",
    "name": "Documentation URL",
    "id": "com.camunda.example.DocumentationRef",
    "description": "An example element template with documentation URL.",
    "appliesTo": [
      "bpmn:ServiceTask"
    ],
    "documentationRef": "https://docs.camunda.io/docs/components/modeler/desktop-modeler/element-templates/",
    "properties": [
      {
        "type": "Hidden",
        "value": "With documentationRef",
        "binding": {
          "type": "property",
          "name": "name"
        }
      }
    ]
  }
]

  
];