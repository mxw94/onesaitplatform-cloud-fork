/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2024 SPAIN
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
package com.minsait.onesait.platform.flowengine.audit.aop;

import java.lang.reflect.Method;
import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.minsait.onesait.platform.audit.aop.BaseAspect;
import com.minsait.onesait.platform.audit.bean.OPAuditError;
import com.minsait.onesait.platform.audit.bean.OPAuditEvent.OperationType;
import com.minsait.onesait.platform.commons.flow.engine.dto.FlowEngineDomain;
import com.minsait.onesait.platform.flowengine.api.rest.pojo.DataflowDTO;
import com.minsait.onesait.platform.flowengine.api.rest.pojo.FlowEngineInsertRequest;
import com.minsait.onesait.platform.flowengine.api.rest.pojo.FlowEngineInvokeRestApiOperationRequest;
import com.minsait.onesait.platform.flowengine.api.rest.pojo.FlowEngineQueryRequest;
import com.minsait.onesait.platform.flowengine.api.rest.pojo.MailRestDTO;
import com.minsait.onesait.platform.flowengine.api.rest.pojo.NotebookInvokeDTO;
import com.minsait.onesait.platform.flowengine.audit.bean.FlowEngineAuditEvent;

import lombok.extern.slf4j.Slf4j;

@Aspect
@Order
@Component
@Slf4j
public class FlowEngineAuditableAspect extends BaseAspect {

	private static final String EXECUTE_FLOWENGINE_AUDITABLE = "execute aspect flowengineAuditable method doRecoveryActions";
	private static final String ERROR_AUDIT_APIMANAGER = "error auditing apimanager doRecoveryActions";
	private static final String EXCEPTION_DETECTED = "Exception Detected while executing ";

	@Autowired
	private FlowEngineAuditProcessor flowEngineAuditProcessor;

	@AfterReturning(returning = "retVal", pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.nodered.communication.NodeRedAdminClientImpl.startFlowEngineDomain(..))")
	public void processStartFlowEngineDomain(JoinPoint joinPoint, FlowEngineAuditable auditable, String retVal) {
		FlowEngineDomain domain = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof FlowEngineDomain) {
				domain = (FlowEngineDomain) o;
			}
		}
		final Method method = getMethod(joinPoint);
		final FlowEngineAuditEvent event = flowEngineAuditProcessor.getEvent(method.getName(), retVal, domain,
				OperationType.START);
		eventProducer.publish(event);

	}

	@AfterReturning(returning = "retVal", pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.nodered.communication.NodeRedAdminClientImpl.createFlowengineDomain(..))")
	public void processCreateFlowEngineDomain(JoinPoint joinPoint, FlowEngineAuditable auditable, String retVal) {
		FlowEngineDomain domain = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof FlowEngineDomain) {
				domain = (FlowEngineDomain) o;
			}
		}
		final Method method = getMethod(joinPoint);
		final FlowEngineAuditEvent event = flowEngineAuditProcessor.getEvent(method.getName(), retVal, domain,
				OperationType.INSERT);
		eventProducer.publish(event);

	}

	@AfterReturning(pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.nodered.communication.NodeRedAdminClientImpl.stopFlowEngineDomain(..))")
	public void processStopFlowEngine(JoinPoint joinPoint, FlowEngineAuditable auditable) {
		String domainId = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof String) {
				domainId = (String) o;
			}
		}
		final Method method = getMethod(joinPoint);
		final FlowEngineAuditEvent event = flowEngineAuditProcessor.getEvent(method.getName(), domainId,
				OperationType.STOP);
		eventProducer.publish(event);

	}

	@AfterReturning(pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.nodered.communication.NodeRedAdminClientImpl.deleteFlowEngineDomain(..))")
	public void processDeleteFlowEngine(JoinPoint joinPoint, FlowEngineAuditable auditable) {
		String domainId = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof String) {
				domainId = (String) o;
			}
		}
		final Method method = getMethod(joinPoint);
		final FlowEngineAuditEvent event = flowEngineAuditProcessor.getEvent(method.getName(), domainId,
				OperationType.DELETE);
		eventProducer.publish(event);

	}

	@AfterReturning(returning = "retVal", pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.submitQuery(..))")
	public void processSubmitQuery(JoinPoint joinPoint, FlowEngineAuditable auditable, String retVal) {
		FlowEngineQueryRequest queryRequest = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof FlowEngineQueryRequest) {
				queryRequest = (FlowEngineQueryRequest) o;
			}
		}
		final FlowEngineAuditEvent event = flowEngineAuditProcessor.getQueryEvent(queryRequest.getOntology(),
				queryRequest.getQuery(), queryRequest.getQueryType(), retVal, queryRequest.getDomainName());

		eventProducer.publish(event);
	}

	@AfterReturning(returning = "retVal", pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.submitInsert(..))")
	public void processInsert(JoinPoint joinPoint, FlowEngineAuditable auditable, String retVal) {
		FlowEngineInsertRequest queryRequest = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof FlowEngineInsertRequest) {
				queryRequest = (FlowEngineInsertRequest) o;
			}
		}
		final FlowEngineAuditEvent event = flowEngineAuditProcessor.getInsertEvent(queryRequest.getOntology(),
				queryRequest.getData(), retVal, queryRequest.getDomainName());

		eventProducer.publish(event);
	}

	@AfterReturning(returning = "retVal", pointcut = "@annotation(auditable) "
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.invokeNotebook(..))")
	public void processInvokeNotebook(JoinPoint joinPoint, FlowEngineAuditable auditable,
			ResponseEntity<String> retVal) {
		NotebookInvokeDTO notebookInvocationData = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof NotebookInvokeDTO) {
				notebookInvocationData = (NotebookInvokeDTO) o;
			}
		}
		final FlowEngineAuditEvent event = flowEngineAuditProcessor.processInvokeNotebook(notebookInvocationData,
				retVal);

		eventProducer.publish(event);
	}

	@AfterReturning(returning = "retVal", pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.invokeRestApiOperation(..))")
	public void processInvokeAPI(JoinPoint joinPoint, FlowEngineAuditable auditable, ResponseEntity<String> retVal) {
		FlowEngineInvokeRestApiOperationRequest invokeRequest = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof FlowEngineInvokeRestApiOperationRequest) {
				invokeRequest = (FlowEngineInvokeRestApiOperationRequest) o;
			}
		}
		final FlowEngineAuditEvent event = flowEngineAuditProcessor.processInvokeAPI(invokeRequest, retVal);

		eventProducer.publish(event);
	}

	@AfterReturning(returning = "retVal", pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.getPipelineStatus(..))")
	public void processCheckDataflowStatus(JoinPoint joinPoint, FlowEngineAuditable auditable,
			ResponseEntity<String> retVal) {
		DataflowDTO dataflowData = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof DataflowDTO) {
				dataflowData = (DataflowDTO) o;
			}
		}
		final FlowEngineAuditEvent event = flowEngineAuditProcessor.processCheckDataflowStatus(
				dataflowData.getDomainName(), dataflowData.getDataflowIdentification(), retVal);

		eventProducer.publish(event);
	}

	@AfterReturning(returning = "retVal", pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.stopDataflow(..))")
	public void processStopDataflow(JoinPoint joinPoint, FlowEngineAuditable auditable, ResponseEntity<String> retVal) {
		DataflowDTO dataflowData = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof DataflowDTO) {
				dataflowData = (DataflowDTO) o;
			}
		}
		final FlowEngineAuditEvent event = flowEngineAuditProcessor.processStopDataflow(dataflowData.getDomainName(),
				dataflowData.getDataflowIdentification(), retVal);

		eventProducer.publish(event);
	}

	@AfterReturning(returning = "retVal", pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.startDataflow(..))")
	public void processStartDataflow(JoinPoint joinPoint, FlowEngineAuditable auditable,
			ResponseEntity<String> retVal) {
		DataflowDTO dataflowData = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof DataflowDTO) {
				dataflowData = (DataflowDTO) o;
			}
		}
		final FlowEngineAuditEvent event = flowEngineAuditProcessor.processStartDataflow(dataflowData.getDomainName(),
				dataflowData.getDataflowIdentification(), retVal);

		eventProducer.publish(event);
	}

	@AfterReturning(pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.sendMail(..))")
	public void processSendMail(JoinPoint joinPoint, FlowEngineAuditable auditable) {
		MailRestDTO mail = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof MailRestDTO) {
				mail = (MailRestDTO) o;
			}
		}
		final FlowEngineAuditEvent event = flowEngineAuditProcessor.processSendMail(mail);

		eventProducer.publish(event);
	}

	@AfterThrowing(pointcut = "@annotation(auditable)"
			+ " && (execution (* com.minsait.onesait.platform.flowengine.nodered.communication.NodeRedAdminClientImpl.startFlowEngineDomain(..))"
			+ " || execution (* com.minsait.onesait.platform.flowengine.nodered.communication.NodeRedAdminClientImpl.createFlowengineDomain(..)))", throwing = "ex")
	public void doRecoveryActions(JoinPoint joinPoint, Exception ex, FlowEngineAuditable auditable) {

		log.debug(EXECUTE_FLOWENGINE_AUDITABLE);
		FlowEngineDomain domain = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof FlowEngineDomain) {
				domain = (FlowEngineDomain) o;
			}
		}

		try {
			final Method method = getMethod(joinPoint);
			final OPAuditError event = flowEngineAuditProcessor.getErrorEvent(method.getName(), domain, ex);
			eventProducer.publish(event);
		} catch (final Exception e) {
			log.error(ERROR_AUDIT_APIMANAGER, e);
		}
	}

	@AfterThrowing(pointcut = "@annotation(auditable)"
			+ " && (execution (* com.minsait.onesait.platform.flowengine.nodered.communication.NodeRedAdminClientImpl.stopFlowEngineDomain(..))"
			+ " || execution (* com.minsait.onesait.platform.flowengine.nodered.communication.NodeRedAdminClientImpl.deleteFlowEngineDomain(..)))", throwing = "ex")
	public void doRecoveryActionsDoamin(JoinPoint joinPoint, Exception ex, FlowEngineAuditable auditable) {

		log.debug(EXECUTE_FLOWENGINE_AUDITABLE);
		String domain = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof String) {
				domain = (String) o;
			}
		}

		try {
			final Method method = getMethod(joinPoint);
			final String message = EXCEPTION_DETECTED + method.getName() + " for domain : " + domain;
			final OPAuditError event = flowEngineAuditProcessor.getErrorEvent(method.getName(), message, domain, ex);
			eventProducer.publish(event);

		} catch (final Exception e) {
			log.error(ERROR_AUDIT_APIMANAGER, e);
		}
	}

	@AfterThrowing(pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.nodered.communication.NodeRedAdminClientImpl.submitQuery(..))", throwing = "ex")
	public void doRecoveryActionsFlowEngineNodeQuery(JoinPoint joinPoint, FlowEngineAuditable auditable, Exception ex) {

		log.debug(EXECUTE_FLOWENGINE_AUDITABLE);
		FlowEngineQueryRequest queryRequest = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof FlowEngineQueryRequest) {
				queryRequest = (FlowEngineQueryRequest) o;
			}
		}

		try {
			final Method method = getMethod(joinPoint);
			final String message = EXCEPTION_DETECTED + method.getName() + ", " + "operation query on ontology "
					+ queryRequest.getOntology() + " with query " + queryRequest.getQuery();

			final OPAuditError event = flowEngineAuditProcessor.getErrorEvent(message, queryRequest.getDomainName(),
					ex);

			eventProducer.publish(event);
		} catch (final Exception e) {
			log.error(ERROR_AUDIT_APIMANAGER, e);
		}
	}

	@AfterThrowing(pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.nodered.communication.NodeRedAdminClientImpl.submitInsert(..))", throwing = "ex")
	public void doRecoveryActionsFlowEngineNodeInsert(JoinPoint joinPoint, FlowEngineAuditable auditable,
			Exception ex) {
		log.debug(EXECUTE_FLOWENGINE_AUDITABLE);
		FlowEngineInsertRequest queryRequest = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof FlowEngineInsertRequest) {
				queryRequest = (FlowEngineInsertRequest) o;
			}
		}

		try {
			final Method method = getMethod(joinPoint);
			final String message = EXCEPTION_DETECTED + method.getName() + ", " + "Operation insert on ontology "
					+ queryRequest.getOntology() + " with data " + queryRequest.getData();

			final OPAuditError event = flowEngineAuditProcessor.getErrorEvent(message, queryRequest.getDomainName(),
					ex);

			eventProducer.publish(event);
		} catch (final Exception e) {
			log.error(ERROR_AUDIT_APIMANAGER, e);
		}
	}

	@AfterThrowing(pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.invokeRestApiOperation(..))", throwing = "ex")
	public void doRecoveryActionsFlowEngineNodeInvokeAPI(JoinPoint joinPoint, FlowEngineAuditable auditable,
			Exception ex) {
		log.debug(EXECUTE_FLOWENGINE_AUDITABLE);
		FlowEngineInvokeRestApiOperationRequest invokeRequest = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof FlowEngineInvokeRestApiOperationRequest) {
				invokeRequest = (FlowEngineInvokeRestApiOperationRequest) o;
			}
		}
		try {
			final Method method = getMethod(joinPoint);
			final String message = EXCEPTION_DETECTED + method.getName() + ", " + "Executing invocation on API [v"
					+ invokeRequest.getApiVersion() + "] - " + invokeRequest.getApiName() + " - Operation: "
					+ invokeRequest.getOperationName() + "(" + invokeRequest.getOperationMethod() + ")";

			final OPAuditError event = flowEngineAuditProcessor.getErrorEvent(message, invokeRequest.getDomainName(),
					ex);

			eventProducer.publish(event);
		} catch (final Exception e) {
			log.error(ERROR_AUDIT_APIMANAGER, e);
		}
	}

	@AfterThrowing(pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.invokeNotebook(..))", throwing = "ex")
	public void doRecoveryActionsFlowEngineNodeInvokeNotebook(JoinPoint joinPoint, FlowEngineAuditable auditable,
			Exception ex) {
		log.debug(EXECUTE_FLOWENGINE_AUDITABLE);
		NotebookInvokeDTO notebookInvocationData = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof NotebookInvokeDTO) {
				notebookInvocationData = (NotebookInvokeDTO) o;
			}
		}

		try {
			final Method method = getMethod(joinPoint);
			final StringBuilder message = new StringBuilder().append(EXCEPTION_DETECTED).append(", ")
					.append(method.getName()).append(", ");
			if (Boolean.TRUE.equals(notebookInvocationData.getExecuteNotebook())) {
				// full notebook execution
				message.append("Executed Notebook ").append(notebookInvocationData.getNotebookId());
			} else {
				// just paragraph execution
				message.append("Executed Paragraph ").append(notebookInvocationData.getParagraphId())
						.append(" from Notebook ").append(notebookInvocationData.getNotebookId());
			}
			final OPAuditError event = flowEngineAuditProcessor.getErrorEvent(message.toString(),
					notebookInvocationData.getDomainName(), ex);

			eventProducer.publish(event);
		} catch (final Exception e) {
			log.error(ERROR_AUDIT_APIMANAGER, e);
		}
	}

	@AfterThrowing(pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.getPipelineStatus(..))", throwing = "ex")
	public void doRecoveryActionsFlowEngineNodeCheclDataflowStatus(JoinPoint joinPoint, FlowEngineAuditable auditable,
			Exception ex) {
		log.debug(EXECUTE_FLOWENGINE_AUDITABLE);
		DataflowDTO dataflowData = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof DataflowDTO) {
				dataflowData = (DataflowDTO) o;
			}
		}
		try {
			final Method method = getMethod(joinPoint);
			final String message = EXCEPTION_DETECTED + method.getName() + ", " + "Check Status on Dataflow "
					+ dataflowData.getDataflowIdentification();

			final OPAuditError event = flowEngineAuditProcessor.getErrorEvent(message.toString(),
					dataflowData.getDomainName(), ex);

			eventProducer.publish(event);
		} catch (final Exception e) {
			log.error(ERROR_AUDIT_APIMANAGER, e);
		}
	}

	@AfterThrowing(pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.stopDataflow(..))", throwing = "ex")
	public void doRecoveryActionsFlowEngineNodeStopDataflow(JoinPoint joinPoint, FlowEngineAuditable auditable,
			Exception ex) {
		log.debug(EXECUTE_FLOWENGINE_AUDITABLE);
		DataflowDTO dataflowData = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof DataflowDTO) {
				dataflowData = (DataflowDTO) o;
			}
		}

		try {
			final Method method = getMethod(joinPoint);
			final String message = EXCEPTION_DETECTED + method.getName() + ", " + "Stop Dataflow "
					+ dataflowData.getDataflowIdentification();

			final OPAuditError event = flowEngineAuditProcessor.getErrorEvent(message.toString(),
					dataflowData.getDomainName(), ex);

			eventProducer.publish(event);
		} catch (final Exception e) {
			log.error(ERROR_AUDIT_APIMANAGER, e);
		}
	}

	@AfterThrowing(pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.startDataflow(..))", throwing = "ex")
	public void doRecoveryActionsFlowEngineNodeStartDataflow(JoinPoint joinPoint, FlowEngineAuditable auditable,
			Exception ex) {
		log.debug(EXECUTE_FLOWENGINE_AUDITABLE);
		DataflowDTO dataflowData = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof DataflowDTO) {
				dataflowData = (DataflowDTO) o;
			}
		}
		try {
			final Method method = getMethod(joinPoint);
			final String message = EXCEPTION_DETECTED + method.getName() + ", " + "Start Dataflow "
					+ dataflowData.getDataflowIdentification();

			final OPAuditError event = flowEngineAuditProcessor.getErrorEvent(message.toString(),
					dataflowData.getDomainName(), ex);

			eventProducer.publish(event);
		} catch (final Exception e) {
			log.error(ERROR_AUDIT_APIMANAGER, e);
		}
	}

	@AfterThrowing(pointcut = "@annotation(auditable)"
			+ " && execution (* com.minsait.onesait.platform.flowengine.api.rest.service.impl.FlowEngineNodeServiceImpl.sendMail(..))", throwing = "ex")
	public void doRecoveryActionsFlowEngineNodeSendMail(JoinPoint joinPoint, FlowEngineAuditable auditable,
			Exception ex) {
		log.debug(EXECUTE_FLOWENGINE_AUDITABLE);
		MailRestDTO mail = null;
		final Object[] values = joinPoint.getArgs();
		for (final Object o : values) {
			if (o instanceof MailRestDTO) {
				mail = (MailRestDTO) o;
			}
		}
		try {
			final Method method = getMethod(joinPoint);
			final String message = EXCEPTION_DETECTED + method.getName() + ", " + "Send Email. TO:"
					+ Arrays.toString(mail.getTo()) + ", SUBJECT: " + mail.getSubject();

			final OPAuditError event = flowEngineAuditProcessor.getErrorEvent(message, mail.getDomainName(), ex);

			eventProducer.publish(event);
		} catch (final Exception e) {
			log.error(ERROR_AUDIT_APIMANAGER, e);
		}
	}
}
