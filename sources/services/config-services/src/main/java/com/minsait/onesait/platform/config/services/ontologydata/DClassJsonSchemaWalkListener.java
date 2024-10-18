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
package com.minsait.onesait.platform.config.services.ontologydata;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Map;

import org.json.JSONObject;
import org.slf4j.Logger;

import com.minsait.onesait.platform.audit.bean.OPAuditError;
import com.minsait.onesait.platform.audit.bean.OPEventFactory;
import com.minsait.onesait.platform.commons.audit.producer.EventProducer;
import com.minsait.onesait.platform.router.service.app.model.OperationModel;
import com.networknt.schema.walk.JsonSchemaWalkListener;

interface DClassJsonSchemaWalkListener extends JsonSchemaWalkListener {

	default void auditWarning(String errorMsg, OperationModel operationModel, EventProducer eventProducer) {
		OPAuditError auditEvent = null;
		auditEvent = OPEventFactory.builder().build().createAuditEventWarning(errorMsg);
		auditEvent.setOperationType(operationModel.getOperationType().name());
		auditEvent.setOntology(operationModel.getOntologyName());
		auditEvent.setUser(operationModel.getUser());
		auditEvent.setMethodName("dataClassError");
		auditEvent.setErrorMessage(errorMsg);

		eventProducer.publish(auditEvent);
	}
	
	default String isRegularFunction(String script, String value) {
		if (script.contains("return value.toUpperCase()")) {
			return value.toUpperCase();
		} else if (script.contains("return value.toLowerCase()")) {
			return value.toLowerCase();

		} else if (script.contains("return value.toDate(")) {
			final int start = script.indexOf("(");
			final int end = script.indexOf(")");
			final int start2 = script.lastIndexOf("(");
			final int end2 = script.lastIndexOf(")");
			String toDate = script.substring(start + 1, end);
			String toString = script.substring(start2 + 1, end2);
			toDate = toDate.replaceAll("'", "");
			toDate = toDate.replaceAll("\"", "");
			toString = toString.replaceAll("'", "");
			toString = toString.replaceAll("\"", "");
			final SimpleDateFormat fromUser = new SimpleDateFormat(toDate);
			final SimpleDateFormat myFormat = new SimpleDateFormat(toString);
			try {
				return myFormat.format(fromUser.parse(value));
			} catch (final ParseException ex) {
				return "0";
			}

		} else if (script.contains("return value.replace(")) {
			final int start = script.indexOf(",");
			final int end = script.indexOf(")");
			String newValue = script.substring(start + 1, end);
			newValue = newValue.replaceAll("'", "");
			newValue = newValue.replaceAll("\"", "");
			newValue = newValue.trim();
			final int oldstart = script.indexOf("(");
			String oldValue = script.substring(oldstart + 1, start);
			oldValue = oldValue.replaceAll("'", "");
			oldValue = oldValue.replaceAll("\"", "");
			oldValue = oldValue.trim();
			return value.replace(oldValue, newValue);

		} else {
			return "0";
		}
	}
	
	default void dataClassError(Map<String, Object> change, String value, OperationModel operationModel, 
			EventProducer eventProducer, Logger log) {
		final String errorType = change.get("error").toString();
		String errorMsg = change.get("errormsg").toString();

		if (errorMsg.contains("${value}")) {
			errorMsg = errorMsg.replace("${value}", value);
		} else if (errorMsg.contains("${rawdata")) {
			final int start = errorMsg.indexOf("{");
			final int end = errorMsg.lastIndexOf("}");
			final String toReplace = errorMsg.substring(start + 1, end);
			final String data = toReplace.replace("rawdata.", "");
			final JSONObject json = new JSONObject(value);
			errorMsg = errorMsg.replace("${" + toReplace + "}", json.getString(data));
		}

		if (errorType.equalsIgnoreCase("error")) {
			throw new DataClassValidationException(errorMsg);
		} else if (errorType.equalsIgnoreCase("warning")) {
			log.error(errorMsg);
			auditWarning(errorMsg, operationModel, eventProducer);
		}
	}
}
