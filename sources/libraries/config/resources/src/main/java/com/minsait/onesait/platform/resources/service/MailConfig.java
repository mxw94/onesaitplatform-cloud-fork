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
package com.minsait.onesait.platform.resources.service;

import static com.minsait.onesait.platform.encryptor.config.JasyptConfig.JASYPT_BEAN;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Properties;

import org.eclipse.angus.mail.util.MailSSLSocketFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import com.minsait.onesait.platform.commons.ActiveProfileDetector;
import com.minsait.onesait.platform.config.components.GlobalConfiguration;
import com.minsait.onesait.platform.config.components.MailConfiguration;
import com.minsait.onesait.platform.config.model.Mailbox;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;
import com.minsait.onesait.platform.config.services.mailbox.MailboxService;
import com.minsait.onesait.platform.config.services.user.UserService;

import lombok.extern.slf4j.Slf4j;

@Configuration
@DependsOn(JASYPT_BEAN)
@Slf4j
public class MailConfig {

	private static final String DEFAULT_SUPPORT_EMAIL = "support@onesaitplatform.com";
	private static final String DEFAULT_PROFILE = "default";

	@Autowired
	private ConfigurationService configurationService;

	@Autowired
	private UserService userService;

	@Autowired
	public MailboxService mailboxService;

	@Autowired
	private ActiveProfileDetector profileDetector;

	@Value("${proxy-mail.host:localhost}")
	private String proxyHost;

	@Value("${proxy-mail.port:8080}")
	private int proxyPort;

	@Bean
	public String supportEmail() {
		String supportEmail;
		GlobalConfiguration globalConfiguration = configurationService
				.getGlobalConfiguration(profileDetector.getActiveProfile());
		if ((globalConfiguration.getEnv().getSupportemail() != null)
				&& (globalConfiguration.getEnv().getSupportemail().get("email-address") != null)) {
			supportEmail = (String) globalConfiguration.getEnv().getSupportemail().get("email-address");
		} else {
			supportEmail = DEFAULT_SUPPORT_EMAIL;
		}
		return supportEmail;
	}

	@Bean("emailSenderDefault")
	@Primary
	public JavaMailSender getJavaMailSenderDefault() {
		final JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		final MailConfiguration configuration = mailConfigurationOSP();
		mailSender.setHost(configuration.getHost());
		mailSender.setPort(configuration.getPort());
		mailSender.setDefaultEncoding(StandardCharsets.UTF_8.name());
		mailSender.setUsername(configuration.getUsername());
		mailSender.setPassword(configuration.getPassword());

		final Properties props = mailSender.getJavaMailProperties();
		props.put("mail.transport.protocol", "smtp");
		props.put("mail.smtp.auth", configuration.getSmtp().isAuth());
		props.put("mail.smtp.starttls.enable", configuration.getSmtp().isStarttls_enable());
		props.put("mail.smtp.starttls.required", configuration.getSmtp().isStarttls_required());
		props.put("mail.smtp.timeout", configuration.getSmtp().getTimeout());
		props.put("mail.smtp.connectiontimeout", configuration.getSmtp().getConnectiontimeout());
		props.put("mail.smtp.writetimeout", configuration.getSmtp().getWritetimeout());
		MailSSLSocketFactory sf;
		try {
			sf = new MailSSLSocketFactory();
			sf.setTrustAllHosts(true);
			props.put("mail.smtp.ssl.socketFactory", sf);
		} catch (final GeneralSecurityException e) {
			log.warn("Could not trust all certificates Mail config");
		}

		if (configuration.getSmtp().getFrom() != null && !configuration.getSmtp().getFrom().isEmpty()) {
			props.put("mail.smtp.from", configuration.getSmtp().getFrom());
		}

		if (proxyHost != null && !proxyHost.equals("localhost")) {
			props.put("mail.smtp.proxy.host", proxyHost);
			props.put("mail.smtp.proxy.port", proxyPort);
		}

		return mailSender;
	}

	@Bean("emailSenderMailbox")
	@Scope("prototype")
	public JavaMailSender getJavaMailSender(String mailboxIdentification, String userId) {
		log.info("get email sender mailbox bean for mailbox: {}", mailboxIdentification);
		User user = userService.getUser(userId);
		if (user == null) {
			log.error("User not found, use emailSenderDefault.");
			return getJavaMailSenderDefault();
		}
		Mailbox mailbox = mailboxService.getMailboxByIdentification(mailboxIdentification, user,
				ResourceAccessType.VIEW);
		if (mailbox == null) {
			log.error("Mailbox not found, use emailSenderDefault.");
			return getJavaMailSenderDefault();
		}
		final JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		mailSender.setHost(mailbox.getHost());
		mailSender.setPort(mailbox.getPort());
		mailSender.setDefaultEncoding(StandardCharsets.UTF_8.name());
		mailSender.setUsername(mailbox.getUsername());
		mailSender.setPassword(mailbox.getCredentials());

		final Properties props = mailSender.getJavaMailProperties();
		props.put("mail.transport.protocol", "smtp");
		props.put("mail.smtp.auth", mailbox.isAuth());
		props.put("mail.smtp.starttls.enable", mailbox.isStarTtlsEnable());
		props.put("mail.smtp.starttls.required", false);
		props.put("mail.smtp.timeout", mailbox.getTimeout());
		props.put("mail.smtp.connectiontimeout", mailbox.getConnectionTimeout());
		props.put("mail.smtp.writetimeout", mailbox.getWriteTimeout());
		MailSSLSocketFactory sf;
		try {
			sf = new MailSSLSocketFactory();
			sf.setTrustAllHosts(true);
			props.put("mail.smtp.ssl.socketFactory", sf);
		} catch (final GeneralSecurityException e) {
			log.warn("Could not trust all certificates Mail config");
		}

		if (mailbox.getMail() != null && !mailbox.getMail().isEmpty()) {
			props.put("mail.smtp.from", mailbox.getMail());
		}

		if (proxyHost != null && !proxyHost.equals("localhost")) {
			props.put("mail.smtp.proxy.host", proxyHost);
			props.put("mail.smtp.proxy.port", proxyPort);
		}

		return mailSender;
	}

	@Bean("mailConfigurationOSP")
	public MailConfiguration mailConfigurationOSP() {
		return configurationService.getMailConfiguration(DEFAULT_PROFILE);
	}

	@Bean("mailFrom")
	public String mailFrom() {
		return mailConfigurationOSP().getSmtp().getFrom();
	}

}
