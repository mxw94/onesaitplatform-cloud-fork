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
package com.minsait.onesait.platform.persistence.querytofile;

import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class DeleteFileScheduler {

	private ScheduledExecutorService scheduler;

	@PostConstruct()
	public void init() {
		// Creates a scheduler with a single thread
		this.scheduler = Executors.newScheduledThreadPool(1);
	}

	public void scheduleFileDeletion(String filePath) {
		Runnable deleteTask = () -> {
			File file = new File(filePath);
			if (file.exists()) {
				boolean deleted = file.delete();
				if (deleted) {
					log.info("Deleted file: {}", filePath);
				} else {
					log.warn("Error deleting file: {}", filePath);
				}
			} else {
				log.info("File does not exist: {}", filePath);
			}
		};

		// Schedule te task
		scheduler.schedule(deleteTask, 1, TimeUnit.HOURS);
		log.info("Scheduled task to delete file: {}", filePath);
	}

	/**
	 * Método de limpieza para cerrar el scheduler al apagar la aplicación.
	 */
	public void shutdown() {
		scheduler.shutdown();
	}

}
