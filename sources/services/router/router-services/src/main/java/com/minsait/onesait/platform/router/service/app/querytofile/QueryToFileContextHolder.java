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
package com.minsait.onesait.platform.router.service.app.querytofile;

import com.minsait.onesait.platform.router.service.app.model.OperationModel.QueryToFileResponseType;

public class QueryToFileContextHolder {
	
	private static final ThreadLocal<Boolean> QUERY_TO_FILE = ThreadLocal.withInitial(() -> Boolean.FALSE);
	
	private static final ThreadLocal<QueryToFileResponseType> QUERY_TO_FILE_RESPONSE_TYPE = ThreadLocal.withInitial(() -> QueryToFileResponseType.DISK);
	
	private static final ThreadLocal<String> USER = new ThreadLocal();
	
	public static Boolean isQueryToFile() {
		return QUERY_TO_FILE.get();
	}

	public static void setQueryToFile(Boolean queryToFile) {
		QUERY_TO_FILE.set(queryToFile);
	}
	
	public static QueryToFileResponseType getQueryToFileResponseType() {
		return QUERY_TO_FILE_RESPONSE_TYPE.get();
	}

	public static void setQueryToFileResponseType(QueryToFileResponseType queryToFileResponseType) {
		QUERY_TO_FILE_RESPONSE_TYPE.set(queryToFileResponseType);
	}
	
	public static String getUser() {
		return USER.get();
	}

	public static void setUser(String user) {
		USER.set(user);
	}
	
	public static void clear() {
		QUERY_TO_FILE.remove();
		QUERY_TO_FILE_RESPONSE_TYPE.remove();
		USER.remove();
	}

	

}
