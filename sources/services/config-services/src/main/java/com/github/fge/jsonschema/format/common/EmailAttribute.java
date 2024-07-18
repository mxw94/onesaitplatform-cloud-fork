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
package com.github.fge.jsonschema.format.common;

import com.github.fge.jackson.NodeType;
import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.format.AbstractFormatAttribute;
import com.github.fge.jsonschema.format.FormatAttribute;
import com.github.fge.jsonschema.processors.data.FullData;
import com.github.fge.msgsimple.bundle.MessageBundle;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;

/**
 * Validator for the {@code email} format attribute.
 *
 * <p>
 * <b>Important note</b>: the basis for email format validation is
 * <a href="http://tools.ietf.org/html/rfc5322">RFC 5322</a>. The RFC mandates
 * that email addresses have a domain part. However, that domain part may
 * consist of a single domain name component. As such, {@code foo@bar} is
 * considered valid.
 * </p>
 */
public final class EmailAttribute extends AbstractFormatAttribute {
	private static final FormatAttribute INSTANCE = new EmailAttribute();

	public static FormatAttribute getInstance() {
		return INSTANCE;
	}

	private EmailAttribute() {
		super("email", NodeType.STRING);
	}

	@Override
	public void validate(final ProcessingReport report, final MessageBundle bundle, final FullData data)
			throws ProcessingException {
		final String value = data.getInstance().getNode().textValue();

		try {
			new InternetAddress(value, true);
		} catch (final AddressException ignored) {
			report.error(newMsg(data, bundle, "err.format.invalidEmail").putArgument("value", value));
		}
	}
}
