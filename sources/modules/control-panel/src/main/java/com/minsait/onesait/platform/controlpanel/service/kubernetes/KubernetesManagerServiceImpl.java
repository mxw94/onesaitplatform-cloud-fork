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
package com.minsait.onesait.platform.controlpanel.service.kubernetes;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.minsait.onesait.platform.config.dto.ContainerDTO;
import com.minsait.onesait.platform.config.dto.DeploymentDTO;
import com.minsait.onesait.platform.config.dto.NodeDTO;
import com.minsait.onesait.platform.config.dto.PodDTO;
import com.minsait.onesait.platform.config.model.Configuration;
import com.minsait.onesait.platform.config.model.Configuration.Type;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;

import io.fabric8.kubernetes.api.model.Container;
import io.fabric8.kubernetes.api.model.ContainerPort;
import io.fabric8.kubernetes.api.model.EnvVar;
import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.api.model.PodList;
import io.fabric8.kubernetes.api.model.Volume;
import io.fabric8.kubernetes.api.model.VolumeMount;
import io.fabric8.kubernetes.api.model.apps.Deployment;
import io.fabric8.kubernetes.api.model.apps.DeploymentList;
import io.fabric8.kubernetes.api.model.apps.StatefulSet;
import io.fabric8.kubernetes.api.model.apps.StatefulSetList;
import io.fabric8.kubernetes.api.model.metrics.v1beta1.ContainerMetrics;
import io.fabric8.kubernetes.api.model.metrics.v1beta1.PodMetrics;
import io.fabric8.kubernetes.api.model.metrics.v1beta1.PodMetricsList;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import io.fabric8.kubernetes.client.dsl.ExecListener;
import io.fabric8.kubernetes.client.dsl.ExecWatch;
import io.fabric8.kubernetes.client.dsl.PrettyLoggable;
import io.fabric8.openshift.client.OpenShiftClient;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class KubernetesManagerServiceImpl implements KubernetesManagerService {

	private KubernetesClient kubernetesClient;
	private Map<String, Object> kubernetesConfiguration;

	@Value("${onesaitplatform.binary-repository.tmp.file.path:/tmp/files/}")
	private String tmpDir;

	@Value("${onesaitplatform.kubernetes.platform.path:/var/log/platform-logs}")
	private String platformLogs;

	@Value("${onesaitplatform.kubernetes.log.lines:20}")
	private int logLines;

	@Value("${onesaitplatform.kubernetes.init:false}")
	private boolean init;

	@Autowired
	ConfigurationService configurationService;

	@PostConstruct
	public void init() {
		if (init) {
			Configuration config = configurationService.getConfiguration(Type.CUSTOM, "KubernetesManager");
			this.kubernetesConfiguration = (Map<String, Object>) configurationService.fromYaml(config.getYmlConfig())
					.get("kubernetesconfiguration");

			String credentials = kubernetesConfiguration.get("credentials").toString();

			if (kubernetesConfiguration.get("type").toString().equalsIgnoreCase("Kubernetes")) {
				final Config configKube = Config.fromKubeconfig(credentials);
				this.kubernetesClient = new KubernetesClientBuilder().withConfig(configKube).build();
			} else {
				String serverUrl = kubernetesConfiguration.get("server_url").toString();
				final Config configKube = new ConfigBuilder()
						.withNamespace(kubernetesConfiguration.get("namespace").toString()).withMasterUrl(serverUrl)
						.withUsername(kubernetesConfiguration.get("username").toString()).withPassword(credentials)
						.build();
				this.kubernetesClient = new KubernetesClientBuilder().withConfig(configKube).build()
						.adapt(OpenShiftClient.class);
			}
		}
	}

	public String getPodLogs(String pod) throws IOException, InterruptedException {
		PrettyLoggable tailLines = kubernetesClient.pods().inNamespace(kubernetesConfiguration.get("namespace").toString())
				.withName(pod).tailingLines(logLines);
		String lines =tailLines.getLog();
		return lines;
	}

	@Override
	public File downloadPlatformLog(String pod) throws IOException, InterruptedException {
		final CountDownLatch execLatch = new CountDownLatch(1);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ExecWatch execWatch = kubernetesClient.pods().inNamespace(kubernetesConfiguration.get("namespace").toString())
				.withName(pod).writingOutput(out).usingListener(new ExecListener() {

					@Override
					public void onOpen() {
					}

					@Override
					public void onFailure(Throwable throwable, Response response) {
						execLatch.countDown();
					}

					@Override
					public void onClose(int i, String s) {
						execLatch.countDown();
					}
				}).exec("ls", "-t", platformLogs);

		execLatch.await();
		execWatch.close();
		out.close();
		List<String> items = Arrays.asList(out.toString().split("\n"));

		List<String> logList = new ArrayList<String>((List<String>) kubernetesConfiguration.get("log_names"));
		for (String l : logList) {

			if (pod.split("-")[0].contains(l.replace("-", ""))) {
				items = items.stream().filter(str -> str.contains(l)).collect(Collectors.toList());
				break;
			}
		}
		String log_file = items.get(0);
		Path file_path = new File(tmpDir + "/" + log_file).toPath();

		if (kubernetesClient.pods().inNamespace(kubernetesConfiguration.get("namespace").toString()).withName(pod)
				.file(platformLogs + "/" + log_file).copy(file_path)) {
			File file = new File(tmpDir + "/" + log_file);
			return file;
		} else {
			throw new IOException();
		}

	}

	@Override
	public String tailPlatformLog(String pod) throws IOException, InterruptedException {
		final CountDownLatch execLatch = new CountDownLatch(1);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ExecWatch execWatch = kubernetesClient.pods().inNamespace(kubernetesConfiguration.get("namespace").toString())
				.withName(pod).writingOutput(out).usingListener(new ExecListener() {

					@Override
					public void onOpen() {
					}

					@Override
					public void onFailure(Throwable throwable, Response response) {
						execLatch.countDown();
					}

					@Override
					public void onClose(int i, String s) {
						execLatch.countDown();
					}
				}).exec("ls", "-t", platformLogs);

		execLatch.await();
		execWatch.close();
		out.close();
		List<String> items = Arrays.asList(out.toString().split("\n"));

		List<String> logList = new ArrayList<String>((List<String>) kubernetesConfiguration.get("log_names"));
		for (String l : logList) {

			if (pod.split("-")[0].contains(l.replace("-", ""))) {
				items = items.stream().filter(str -> str.contains(l)).collect(Collectors.toList());
				break;
			}
		}
		String log_file = items.get(0);
		InputStream file_stream = kubernetesClient.pods()
				.inNamespace(kubernetesConfiguration.get("namespace").toString()).withName(pod)
				.file(platformLogs + "/" + log_file).read();
		
		String text = new String(file_stream.readAllBytes(), StandardCharsets.UTF_8);

		file_stream.close();
		
		List<String> lines = Arrays.asList(text.split("\n"));
		
		List<String> loglines = lines.subList(Math.max(0, lines.size() - logLines), lines.size());
		
		return StringUtils.join(loglines, "\n");

	}

	@Override
	public String tailLog(String pod, String desiredLog, String path) throws IOException, InterruptedException {
		final CountDownLatch execLatch = new CountDownLatch(1);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ExecWatch execWatch = kubernetesClient.pods().inNamespace(kubernetesConfiguration.get("namespace").toString())
				.withName(pod).writingOutput(out).usingListener(new ExecListener() {

					@Override
					public void onOpen() {
					}

					@Override
					public void onFailure(Throwable throwable, Response response) {
						execLatch.countDown();
					}

					@Override
					public void onClose(int i, String s) {
						execLatch.countDown();
					}
				}).exec("ls", "-t", path);

		execLatch.await();
		execWatch.close();
		out.close();
		List<String> items = Arrays.asList(out.toString().split("\n"));
		items = items.stream().filter(str -> str.contains(desiredLog)).collect(Collectors.toList());
		String log_file = items.get(0);
		InputStream file_stream = kubernetesClient.pods()
				.inNamespace(kubernetesConfiguration.get("namespace").toString()).withName(pod)
				.file(path + "/" + log_file).read();
		
		String text = new String(file_stream.readAllBytes(), StandardCharsets.UTF_8);
		
		file_stream.close();
		
		List<String> lines = Arrays.asList(text.split("\n"));
		
		List<String> loglines = lines.subList(Math.max(0, lines.size() - logLines), lines.size());
		
		return StringUtils.join(loglines, "\n");

	}

	@Override
	public File downloadLog(String pod, String desiredLog, String path) throws IOException, InterruptedException {
		final CountDownLatch execLatch = new CountDownLatch(1);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ExecWatch execWatch = kubernetesClient.pods().inNamespace(kubernetesConfiguration.get("namespace").toString())
				.withName(pod).writingOutput(out).usingListener(new ExecListener() {

					@Override
					public void onOpen() {
					}

					@Override
					public void onFailure(Throwable throwable, Response response) {
						execLatch.countDown();
					}

					@Override
					public void onClose(int i, String s) {
						execLatch.countDown();
					}
				}).exec("ls", "-t", path);

		execLatch.await();
		execWatch.close();
		out.close();
		List<String> items = Arrays.asList(out.toString().split("\n"));
		items = items.stream().filter(str -> str.contains(desiredLog)).collect(Collectors.toList());
		String log_file = items.get(0);
		Path file_path = new File(tmpDir + "/" + log_file).toPath();
		if (kubernetesClient.pods().inNamespace(kubernetesConfiguration.get("namespace").toString()).withName(pod)
				.file(path + "/" + log_file).copy(file_path)) {
			File file = new File(tmpDir + "/" + log_file);
			return file;
		} else {
			throw new IOException();
		}

	}

	@Override
	public List<String> getLogList(String pod, String path) throws IOException, InterruptedException {
		final CountDownLatch execLatch = new CountDownLatch(1);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ExecWatch execWatch = kubernetesClient.pods().inNamespace(kubernetesConfiguration.get("namespace").toString())
				.withName(pod).writingOutput(out).usingListener(new ExecListener() {

					@Override
					public void onOpen() {
					}

					@Override
					public void onFailure(Throwable throwable, Response response) {
						execLatch.countDown();
					}

					@Override
					public void onClose(int i, String s) {
						execLatch.countDown();
					}
				}).exec("ls", path);

		execLatch.await();
		execWatch.close();
		out.close();
		List<String> items = Arrays.asList(out.toString().split("\n"));
		return items;

	}

	@Override
	public List<PodDTO> getPodsByDeployment(String deployment) throws IOException {
		DeploymentDTO deploymentDTO = getModuleInfoByNamespaceAndServiceName(deployment);

		if (deploymentDTO.getPodsDTO() != null && !deploymentDTO.getPodsDTO().isEmpty()) {
			return deploymentDTO.getPodsDTO();
		} else {
			return deploymentDTO.getPodsDTOTemplate();
		}
	}

	@Override
	public List<DeploymentDTO> getModulesByNamespace() throws IOException {
		DeploymentList dpList = kubernetesClient.apps().deployments()
				.inNamespace(kubernetesConfiguration.get("namespace").toString()).list();
		StatefulSetList stateList = kubernetesClient.apps().statefulSets()
				.inNamespace(kubernetesConfiguration.get("namespace").toString()).list();
		List<DeploymentDTO> moduleList = new ArrayList<DeploymentDTO>();
		PodList pods = kubernetesClient.pods().inNamespace(kubernetesConfiguration.get("namespace").toString()).list();
		dpList.getItems().forEach(d -> {
			DeploymentDTO dp = new DeploymentDTO(d.getMetadata().getLabels().get("app"), d.getMetadata().getName(),
					d.getMetadata().getNamespace(), 0, "Workload", true, d.getSpec().getReplicas(),
					d.getMetadata().getLabels(), d.getMetadata().getCreationTimestamp(),
					d.getMetadata().getAnnotations(),
					d.getSpec().getTemplate().getSpec().getContainers().get(0).getImage());
			moduleList.add(dp);
		});
		stateList.getItems().forEach(d -> {
			DeploymentDTO dp = new DeploymentDTO(d.getMetadata().getName(), d.getMetadata().getName(),
					d.getMetadata().getNamespace(), 0, "Stateful Set", true, d.getSpec().getReplicas(),
					d.getMetadata().getLabels(), d.getMetadata().getCreationTimestamp(),
					d.getMetadata().getAnnotations(),
					d.getSpec().getTemplate().getSpec().getContainers().get(0).getImage());
			moduleList.add(dp);
		});
		for (Pod d : pods.getItems()) {
			String serviceName = d.getMetadata().getLabels().get("app");
			moduleList.forEach(m -> {
				if (m.getServiceName() != null && m.getServiceName().equalsIgnoreCase(serviceName)) {
					if (d.getStatus().getPhase().equalsIgnoreCase("running")) {
						m.setNumOfPods(m.getNumOfPods() + 1);
					}
					m.setCreatedAt(d.getStatus().getStartTime());
				}
			});
		}

		PodMetricsList podMetricsList = kubernetesClient.top().pods()
				.inNamespace(kubernetesConfiguration.get("namespace").toString()).metrics();

		podMetricsList.getItems().forEach(p -> {

			p.getContainers().forEach(c -> {
				moduleList.forEach(m -> {
					if (m.getServiceName() != null
							&& m.getServiceName().equalsIgnoreCase(p.getMetadata().getLabels().get("app"))) {
						m.setMemory(m.getMemory() + Float.parseFloat(c.getUsage().get("memory").getAmount()) / 1000);
						m.setCpu(m.getCpu() + Float.parseFloat(c.getUsage().get("cpu").getAmount()) / 1000000000);
					}
				});
			});
		});
		float totalcpu = 0f;
		for (DeploymentDTO dp : moduleList) {
			totalcpu = totalcpu + dp.getCpu();
		}
		log.info("total: " + totalcpu);
		return moduleList;
	}

	@Override
	public DeploymentDTO getModuleInfoByNamespaceAndServiceName(String serviceName) throws IOException {
		DeploymentList dpList = kubernetesClient.apps().deployments()
				.inNamespace(kubernetesConfiguration.get("namespace").toString()).list();
		StatefulSetList stateList = kubernetesClient.apps().statefulSets()
				.inNamespace(kubernetesConfiguration.get("namespace").toString()).list();
		PodList pods = kubernetesClient.pods().inNamespace(kubernetesConfiguration.get("namespace").toString()).list();
		DeploymentDTO module = new DeploymentDTO();
		for (Deployment d : dpList.getItems()) {
			if (serviceName.equals(d.getMetadata().getLabels().get("app"))) {
				module = new DeploymentDTO(d.getMetadata().getLabels().get("app"), d.getMetadata().getName(),
						d.getMetadata().getNamespace(), 0, "Workload", true, d.getSpec().getReplicas(),
						d.getMetadata().getLabels(), d.getMetadata().getCreationTimestamp(),
						d.getMetadata().getAnnotations(),
						d.getSpec().getTemplate().getSpec().getContainers().get(0).getImage());

				PodDTO podDTOTemplate = new PodDTO(d.getSpec().getTemplate().getMetadata().getName(),
						d.getSpec().getTemplate().getMetadata().getLabels(),
						d.getSpec().getTemplate().getMetadata().getAnnotations(),
						d.getSpec().getTemplate().getSpec().getDnsPolicy(),
						d.getSpec().getTemplate().getMetadata().getLabels().get("app"),
						d.getSpec().getTemplate().getSpec().getTerminationGracePeriodSeconds().toString(),
						getStorage(d.getSpec().getTemplate().getSpec().getVolumes()));

				List<ContainerDTO> containerDTOList = new ArrayList<ContainerDTO>();

				for (Container container : d.getSpec().getTemplate().getSpec().getContainers()) {

					ContainerDTO containerDTOTemplate = new ContainerDTO(serviceName, container.getName(),
							container.getImage(), container.getImagePullPolicy(), getPorts(container.getPorts()),
							container.getCommand().toString(), getEnvVar(container.getEnv()),
							getContainerStorage(container.getVolumeMounts()));

					containerDTOList.add(containerDTOTemplate);
				}
				podDTOTemplate.setContainerList(containerDTOList);
				module.getPodsDTOTemplate().add(podDTOTemplate);
			}
		}

		for (StatefulSet d : stateList.getItems()) {
			if (serviceName.equals(d.getMetadata().getName())) {
				module = new DeploymentDTO(d.getMetadata().getName(), d.getMetadata().getName(),
						d.getMetadata().getNamespace(), 0, "Stateful Set", true, d.getSpec().getReplicas(),
						d.getMetadata().getLabels(), d.getMetadata().getCreationTimestamp(),
						d.getMetadata().getAnnotations(),
						d.getSpec().getTemplate().getSpec().getContainers().get(0).getImage());

				PodDTO podDTOTemplate = new PodDTO(d.getSpec().getTemplate().getMetadata().getName(),
						d.getSpec().getTemplate().getMetadata().getLabels(),
						d.getSpec().getTemplate().getMetadata().getAnnotations(),
						d.getSpec().getTemplate().getSpec().getDnsPolicy(),
						d.getSpec().getTemplate().getMetadata().getLabels().get("app"),
						d.getSpec().getTemplate().getSpec().getTerminationGracePeriodSeconds().toString(),
						getStorage(d.getSpec().getTemplate().getSpec().getVolumes()));

				List<ContainerDTO> containerDTOList = new ArrayList<ContainerDTO>();

				for (Container container : d.getSpec().getTemplate().getSpec().getContainers()) {

					ContainerDTO containerDTOTemplate = new ContainerDTO(serviceName, container.getName(),
							container.getImage(), container.getImagePullPolicy(), getPorts(container.getPorts()),
							container.getCommand().toString(), getEnvVar(container.getEnv()),
							getContainerStorage(container.getVolumeMounts()));

					containerDTOList.add(containerDTOTemplate);
				}

				podDTOTemplate.setContainerList(containerDTOList);
				module.getPodsDTOTemplate().add(podDTOTemplate);
			}
		}
		;

		for (Pod d : pods.getItems()) {
			if (module.getServiceName() != null
					&& module.getServiceName().equalsIgnoreCase(d.getMetadata().getLabels().get("app"))) {

				PodDTO podDTO = new PodDTO(d.getMetadata().getName(), d.getMetadata().getLabels(),
						d.getMetadata().getAnnotations(), d.getSpec().getDnsPolicy(),
						d.getMetadata().getLabels().get("app"),
						d.getSpec().getTerminationGracePeriodSeconds().toString(),
						getStorage(d.getSpec().getVolumes()));

				podDTO.setStartTime(d.getStatus().getStartTime());
				module.setCreatedAt(d.getStatus().getStartTime());

				List<ContainerDTO> containerDTOList = new ArrayList<ContainerDTO>();

				for (Container container : d.getSpec().getContainers()) {
					ContainerDTO containerDTO = new ContainerDTO(serviceName, container.getName(), container.getImage(),
							container.getImagePullPolicy(), getPorts(container.getPorts()),
							container.getCommand().toString(), getEnvVar(container.getEnv()),
							getContainerStorage(container.getVolumeMounts()));

					// containerResourceCPUReservation;
					// containerResourceMemoryReservation;
					// containerResourceCPULimit;
					// containerResourceMemoryLimit;
					// containerResourceGPULimit;

					containerDTOList.add(containerDTO);
				}

				podDTO.setContainerList(containerDTOList);

				if (d.getStatus().getPhase().equalsIgnoreCase("running")) {
					module.setNumOfPods(module.getNumOfPods() + 1);
				}

				module.getPodsDTO().add(podDTO);
			}
		}
		;

		PodMetricsList podMetricsList = kubernetesClient.top().pods()
				.inNamespace(kubernetesConfiguration.get("namespace").toString()).metrics();

		for (PodMetrics p : podMetricsList.getItems()) {
			for (ContainerMetrics c : p.getContainers()) {
				if (module.getServiceName() != null
						&& module.getServiceName().equalsIgnoreCase(p.getMetadata().getLabels().get("app"))) {
					module.setMemory(
							module.getMemory() + Float.parseFloat(c.getUsage().get("memory").getAmount()) / 1000);
					module.setCpu(module.getCpu() + Float.parseFloat(c.getUsage().get("cpu").getAmount()) / 1000000000);
				}
			}
			;
		}
		;
		float totalcpu = 0f;
		totalcpu = totalcpu + module.getCpu();
		log.debug("total: " + totalcpu);

		return module;
	}

	@Override
	public List<NodeDTO> getNodeMetrics() throws JsonMappingException, JsonProcessingException {
		List<NodeDTO> list = new ArrayList<NodeDTO>();
		kubernetesClient.nodes().list().getItems().forEach(n -> {

			NodeDTO dto = new NodeDTO();
			dto.setCpu(n.getStatus().getAllocatable().get("cpu").toString());
			dto.setMemory(n.getStatus().getAllocatable().get("memory").getAmount().toString());
			dto.setName(n.getMetadata().getName());
			dto.setStorage(n.getStatus().getAllocatable().get("ephemeral-storage").getAmount().toString());
			dto.setNumpods(n.getStatus().getAllocatable().get("pods").getAmount().toString());
			list.add(dto);
			n.getStatus().getConditions().forEach(c -> {
				log.debug(c.getStatus());
				log.debug(c.getMessage());
				log.debug(c.getReason());
				log.debug(c.getType());
			});
		});
		return list;
	}

	@Override
	public boolean resumeDeployment(String deploymentName) throws JsonMappingException, JsonProcessingException {
		try {
			Deployment dep = kubernetesClient.apps().deployments()
					.inNamespace(kubernetesConfiguration.get("namespace").toString()).withName(deploymentName).rolling()
					.resume();
			dep.getStatus();
			return true;
		} catch (Exception e) {
		}
		try {
			kubernetesClient.apps().statefulSets().inNamespace(kubernetesConfiguration.get("namespace").toString())
					.withName(deploymentName).rolling().resume();
			return true;
		} catch (Exception e) {
			log.error("Error:", e);

		}
		return false;
	}

	@Override
	public boolean pauseDeployment(String deploymentName) throws JsonMappingException, JsonProcessingException {
		try {
			Deployment dep = kubernetesClient.apps().deployments()
					.inNamespace(kubernetesConfiguration.get("namespace").toString()).withName(deploymentName).rolling()
					.pause();
			return true;
		} catch (Exception e) {
		}
		try {
			kubernetesClient.apps().statefulSets().inNamespace(kubernetesConfiguration.get("namespace").toString())
					.withName(deploymentName).rolling().pause();
			return true;
		} catch (Exception e) {
			log.error("Error", e);
		}
		return false;
	}

	@Override
	public boolean restartDeployment(String deploymentName) {
		try {
			kubernetesClient.apps().deployments().inNamespace(kubernetesConfiguration.get("namespace").toString())
					.withName(deploymentName).rolling().restart();
			return true;
		} catch (Exception e) {
		}
		try {
			kubernetesClient.apps().statefulSets().inNamespace(kubernetesConfiguration.get("namespace").toString())
					.withName(deploymentName).rolling().restart();
			return true;
		} catch (Exception e) {
			log.error("Error", e);
		}
		return false;
	}

	@Override
	public boolean updateDeploymentImage(String deploymentName, String image) {
		try {
			kubernetesClient.apps().deployments().inNamespace(kubernetesConfiguration.get("namespace").toString())
					.withName(deploymentName).rolling().updateImage(image);
			return true;
		} catch (Exception e) {
		}
		try {
			kubernetesClient.apps().statefulSets().inNamespace(kubernetesConfiguration.get("namespace").toString())
					.withName(deploymentName).rolling().updateImage(image);
			return true;
		} catch (Exception e) {
			log.error("Error", e);

		}
		return false;
	}

	@Override
	public boolean scaleDeployment(String deploymentName, int scale) {
		try {
			kubernetesClient.apps().deployments().inNamespace(kubernetesConfiguration.get("namespace").toString())
					.withName(deploymentName).scale(scale);
			return true;
		} catch (Exception e) {
		}
		try {
			kubernetesClient.apps().statefulSets().inNamespace(kubernetesConfiguration.get("namespace").toString())
					.withName(deploymentName).scale(scale);
			return true;
		} catch (Exception e) {
			log.error("Error", e);
		}
		return false;
	}

	private Map<String, String> getEnvVar(List<EnvVar> env) {
		Map<String, String> envVarList = new HashMap<String, String>();
		for (EnvVar envVar : env) {
			envVarList.put(envVar.getName(), envVar.getValue());
		}
		return envVarList;
	}

	private Map<String, String> getContainerStorage(List<VolumeMount> volumeMounts) {
		Map<String, String> storageMap = new HashMap<String, String>();
		for (VolumeMount containerStorage : volumeMounts) {
			storageMap.put(containerStorage.getName(), containerStorage.getMountPath());
		}
		return storageMap;
	}

	private Map<String, Integer> getPorts(List<ContainerPort> ports) {
		Map<String, Integer> portsMap = new HashMap<String, Integer>();
		for (ContainerPort port : ports) {
			portsMap.put(port.getName(), port.getContainerPort());
		}
		return portsMap;
	}

	private Map<String, String> getStorage(List<Volume> volumes) {
		Map<String, String> storage = new HashMap<String, String>();

		for (Volume volume : volumes) {
			if (volume.getPersistentVolumeClaim() != null) {
				storage.put(volume.getName(), volume.getPersistentVolumeClaim().getClaimName());
			}
		}
		return storage;
	}
}
