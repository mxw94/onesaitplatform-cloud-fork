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
package com.minsait.onesait.platform.llm.flow.manager;

import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.apache.commons.exec.CommandLine;
import org.apache.commons.exec.DefaultExecuteResultHandler;
import org.apache.commons.exec.DefaultExecutor;
import org.apache.commons.exec.ExecuteException;
import org.apache.commons.exec.ExecuteWatchdog;
import org.apache.commons.exec.PumpStreamHandler;
import org.eclipse.jetty.util.RolloverFileOutputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.minsait.onesait.platform.llm.flow.manager.sync.LlmFlowManagerSyncMonitor;
import com.minsait.onesait.platform.llm.flow.service.LlmFlowManagerAdminService;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class LlmFlowManagerLauncher {
	
	@Value("${onesaitplatform.flowise.node.path}")
	private String nodePath;
	@Value("${onesaitplatform.flowise.launcher.path}")
	private String flowiseLauncherPath;
	@Value("${onesaitplatform.flowise.launcher.job}")
	private String flowiseManegerJob;
	@Value("${onesaitplatform.flowise.launcher.reboot.delay.seconds:10}")
	private int rebootDelay;
	@Value("${onesaitplatform.flowise.launcher.logging.retain.days:5}")
	private int debugRatainDays;
	@Value("${onesaitplatform.flowise.launcher.logging.append: false}")
	private Boolean logAppend;
	@Value("${onesaitplatform.flowise.launcher.logging.log:/tmp/log/flowise/}")
	private String debugLog;
	@Value("${onesaitplatform.flowise.launcher.failsbeforestop.max:10}")
	private int maxFailsNumber;
	@Value("${onesaitplatform.flowise.launcher.failsbeforestop.time.millis:60000}")
	private int failsBeforeStopMillis;
	@Value("${onesaitplatform.flowise.launcher.logging.active:true}")
	private Boolean loggingEnabled;
	
	@Autowired
	private LlmFlowManagerAdminService flowiseManagerAdminService;

	@Autowired
	private LlmFlowManagerSyncMonitor flowiseManegerMonitor;
	
	private ExecutorService exService = Executors.newSingleThreadExecutor();
	
	
	@PostConstruct
	public void init() {

		if (null != nodePath && null != flowiseLauncherPath) {
			FlowiseLauncherExecutionThread launcherThread = new FlowiseLauncherExecutionThread(this.nodePath,
					this.flowiseManegerJob, this.flowiseLauncherPath, this.maxFailsNumber, this.failsBeforeStopMillis,
					this.loggingEnabled, this.debugLog);

			exService.execute(launcherThread);
		}
	}

	@PreDestroy
	public void destroy() {
		this.exService.shutdown();
	}
	
	private class FlowiseLauncherExecutionThread implements Runnable {
		
		private String nodePath;
		private String workingPath;
		private String launcherJob;
		private int maxFailsNumber;
		private int failsBeforeStopMillis;
		private boolean stop;
		private long lastFailTimestamp;
		private int consecutiveFails;
		private Boolean loggingEnabled;
		private String logPath;
		
		public FlowiseLauncherExecutionThread(String nodePath, String launcherJob, String workingPath,
				int maxFailsNumber, int failsBeforeStopMillis, Boolean enableDebugging, String logPath) {
			this.nodePath = nodePath;
			this.workingPath = workingPath;
			this.launcherJob = launcherJob;
			this.maxFailsNumber = maxFailsNumber;
			this.failsBeforeStopMillis = failsBeforeStopMillis;

			this.stop = false;
			this.lastFailTimestamp = 0;
			this.consecutiveFails = 0;
			this.loggingEnabled = enableDebugging;
			this.logPath = logPath;
		}

		
		@Override
		public void run() {
			flowiseManagerAdminService.resetSynchronizedWithBDC();
			flowiseManegerMonitor.stopMonitor();
			CommandLine commandLine = new CommandLine(this.nodePath);
			commandLine.addArgument(this.launcherJob);
			
			DefaultExecutor executor = new DefaultExecutor();
			executor.setExitValue(0);
			executor.setWorkingDirectory(new File(this.workingPath));
			flowiseManegerMonitor.startMonitor();
			
			while (!stop) {
				try {
					flowiseManagerAdminService.stopFlowiseManager();
				} catch (Exception e) {
					log.warn("Could not stop LLM Flow Manafer.");
				}
				try {
					flowiseManagerAdminService.resetSynchronizedWithBDC();
					flowiseManegerMonitor.stopMonitor();
					TimeUnit.SECONDS.sleep(rebootDelay);
	
					ExecuteWatchdog watchDog = new ExecuteWatchdog(ExecuteWatchdog.INFINITE_TIMEOUT);
					executor.setWatchdog(watchDog);
	
					DefaultExecuteResultHandler handler = new DefaultExecuteResultHandler() {
						@Override
						public void onProcessComplete(final int exitValue) {
							super.onProcessComplete(exitValue);
						}
	
						@Override
						public void onProcessFailed(final ExecuteException e) {
							super.onProcessFailed(e);
							processFail();
						}
					};
					if (loggingEnabled) {
						executor.setStreamHandler(new PumpStreamHandler(new RolloverFileOutputStream(
								logPath + File.separator + "flowiseManager.yyyy_mm_dd.log", logAppend, debugRatainDays)));
					}
					executor.execute(commandLine, handler);
					flowiseManegerMonitor.startMonitor();
					handler.waitFor();
				} catch (Exception e) {
					log.error("Error arrancando NodeRED", e);
					this.processFail();
				}
			}
		}
		
		public void stop() {
			this.stop = true;
			flowiseManegerMonitor.stopMonitor();
		}
		
		private void processFail() {
			long currentTimestamp = System.currentTimeMillis();
			// Hace mas de 1 minuto del ultimo fallo
			if (currentTimestamp > lastFailTimestamp + this.failsBeforeStopMillis) {
				this.consecutiveFails = 1;
			} else {
				this.consecutiveFails++;
			}
			lastFailTimestamp = System.currentTimeMillis();
			if (this.consecutiveFails > this.maxFailsNumber) {
				this.stop();
			}
		}
	}
}
