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
package com.minsait.onesait.platform.persistence.presto.object.storage;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.minsait.onesait.platform.commons.ActiveProfileDetector;
import com.minsait.onesait.platform.config.components.GlobalConfiguration;
import com.minsait.onesait.platform.config.model.VirtualBucket;
import com.minsait.onesait.platform.config.model.OntologyPresto;
import com.minsait.onesait.platform.config.repository.VirtualBucketRepository;
import com.minsait.onesait.platform.config.repository.OntologyPrestoRepository;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;
import com.minsait.onesait.platform.config.services.objectstorage.ObjectStorageService;

import io.minio.MinioClient;
import io.minio.UploadObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.InternalException;
import io.minio.errors.InvalidBucketNameException;
import io.minio.errors.InvalidResponseException;
import io.minio.errors.ServerException;
import io.minio.errors.XmlParserException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@Lazy
@Qualifier("ExternalS3Service")
public class ExternalS3ServiceImpl implements PrestoObjectStorageService {

	@Autowired
	private OntologyPrestoRepository ontologyRepository;

	@Autowired
	private VirtualBucketRepository bucketRepository;

	@Autowired
	@Lazy
	private ObjectStorageService objectStorageService;

	@Autowired
	private ConfigurationService configurationService;

	@Autowired
	private ActiveProfileDetector profileDetector;

	private static final String EXTERNAL_LOCATION = "external_location";

	private MinioClient s3Client;

	@PostConstruct
	public void init() {
		try {
			final GlobalConfiguration config = configurationService
					.getGlobalConfiguration(profileDetector.getActiveProfile());

			if ((config.getEnv().getExternals3() != null)
					&& (config.getEnv().getExternals3().get("s3-endpoint") != null)
					&& (config.getEnv().getExternals3().get("access-key") != null)
					&& (config.getEnv().getExternals3().get("secret-key") != null)) {

				final String accessKey = (String) config.getEnv().getExternals3().get("access-key");
				final String secretKey = (String) config.getEnv().getExternals3().get("secret-key");
				final String url = (String) config.getEnv().getExternals3().get("s3-endpoint");
				final URI uri = new URI(url);

				if (uri.getPort() != -1) {
					s3Client = MinioClient.builder().endpoint(uri.getHost(), uri.getPort(), false)
							.credentials(accessKey, secretKey).build();
				} else {
					s3Client = MinioClient.builder().endpoint(url).credentials(accessKey, secretKey).build();
				}

			}
		} catch (final Exception e) {
			log.error("Error initializing S3 Client", e);
		}
	}

	@Override
	public void createBucketDirectory(String ontology) throws PrestoObjectStorageException {

		final VirtualBucket b = getBucketObjectForOntology(ontology);
		final String path = b.getBucket_path() + getOntologyPathIntoBucket(ontology);

		final String uuid = java.util.UUID.randomUUID().toString();
		final File file = new File(uuid);
		try {
			file.createNewFile();
		} catch (final IOException e1) {
			log.error("Unable to create file {} for presto bucket {}", uuid, b.getBucket_name());
		}
		try {
			s3Client.uploadObject(UploadObjectArgs.builder().bucket(b.getBucket_name()).object(path + "/" + uuid)
					.filename(uuid).build());
		} catch (InvalidKeyException | ErrorResponseException | IllegalArgumentException | InsufficientDataException
				| InternalException | InvalidResponseException | NoSuchAlgorithmException | ServerException
				| XmlParserException | IOException | InvalidBucketNameException e) {
			file.delete();
			log.error("Error creating directory in bucket {} : {} ", b.getBucket_name(), e.getMessage());
			throw new PrestoObjectStorageException(e.getMessage(), e);
		}
		file.delete();
	}

	@Override
	public boolean validateBucketString(String ontology, String statement) {

		final String validBucket = getExternalLocationForOntology(ontology);

		final int indexExternalLocation = statement.toLowerCase().indexOf(EXTERNAL_LOCATION);
		if (indexExternalLocation == -1) {
			return false;
		}

		String str = statement.substring(indexExternalLocation + EXTERNAL_LOCATION.length()).trim();
		if (str.indexOf("=") == 0 && str.substring(1).trim().indexOf("'") == 0) {
			str = str.substring(str.indexOf("'") + 1).trim();
			if (str.length() > validBucket.length()) {
				str = str.substring(0, validBucket.length());
				if (str.equals(validBucket)) {
					return true;
				}
			}
		}

		return false;
	}

	private String getOntologyPathIntoBucket(String ontology) {
		return "/" + ontology.toLowerCase() + "/";
	}

	private VirtualBucket getBucketObjectForOntology(String ontology) {
		final OntologyPresto o = ontologyRepository.findOntologyPrestoByOntologyIdentification(ontology);
		return bucketRepository.findByIdentification(o.getBucket().getIdentification());
	}

	@Override
	public void createUserAndBucketIfNotExists(String userId) throws PrestoObjectStorageException {
		throw new PrestoObjectStorageException("Not implemented method");
	}

	@Override
	public void uploadMultipartFileForOntology(MultipartFile file, String ontology)
			throws PrestoObjectStorageException {
		throw new PrestoObjectStorageException("Not implemented method");
	}

	@Override
	public String getExternalLocationForOntology(String ontology) {
		final VirtualBucket bucket = getBucketObjectForOntology(ontology);
		return bucket.getBucket_url() + getOntologyPathIntoBucket(ontology);
	}

	@Override
	public String getBucketForOntology(String ontology) {
		final VirtualBucket bucket = getBucketObjectForOntology(ontology);
		return bucket.getBucket_name();
	}

	@Override
	public void removeBucketDirectoryAndDataFromOntology(String ontology) throws PrestoObjectStorageException {
		throw new PrestoObjectStorageException("Not implemented method");
	}

}
