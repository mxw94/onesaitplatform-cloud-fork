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
package com.minsait.onesait.platform.onesaitplatform.plugin.manager.config.converters;

import org.eclipse.persistence.descriptors.ClassDescriptor;
import org.eclipse.persistence.mappings.DatabaseMapping;
import org.eclipse.persistence.sessions.Session;
import org.eclipse.persistence.tools.schemaframework.IndexDefinition;

public class PostgresNamingStrategy extends LowerCaseNamingStrategy {

    @Override
    public void customize(Session session) throws Exception {
    	
    	for (ClassDescriptor descriptor : session.getDescriptors().values()) {
    		if(!descriptor.getTables().isEmpty() && descriptor.getTableName().equalsIgnoreCase("USER")) {
    			descriptor.setTableName("app_user");
    			for (IndexDefinition index : descriptor.getTables().get(0).getIndexes()) {
                  index.setTargetTable("app_user");
              }
    		}
    		
    		for (DatabaseMapping mapping : descriptor.getMappings()) {
    			if(null != mapping.getField() && mapping.getField().getName().equalsIgnoreCase("USER")) {
    				mapping.getField().setName("app_user");
    			}
    		}
        }
    	
    	super.customize(session);
    }


}
