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

import org.eclipse.persistence.config.SessionCustomizer;
import org.eclipse.persistence.descriptors.ClassDescriptor;
import org.eclipse.persistence.mappings.AggregateCollectionMapping;
import org.eclipse.persistence.mappings.DatabaseMapping;
import org.eclipse.persistence.mappings.DirectToFieldMapping;
import org.eclipse.persistence.mappings.ManyToOneMapping;
import org.eclipse.persistence.mappings.OneToManyMapping;
import org.eclipse.persistence.mappings.ManyToManyMapping;
import org.eclipse.persistence.mappings.OneToOneMapping;
import org.eclipse.persistence.queries.ObjectLevelModifyQuery;
import org.eclipse.persistence.queries.WriteObjectQuery;
import org.eclipse.persistence.sessions.Session;

public class LowerCaseNamingStrategy implements SessionCustomizer {

    @Override
    public void customize(Session session) throws Exception {
    	for (ClassDescriptor descriptor : session.getDescriptors().values()) {
    		
    		if(!descriptor.getTables().isEmpty()) {
    			descriptor.setTableName(descriptor.getTableName().toLowerCase());
    		}
    		
    		descriptor.getMappings().forEach(mapping -> {
    			if(null != mapping.getField()) {
    				mapping.getField().setName(mapping.getField().getName().toLowerCase());
    			}else if (mapping instanceof ManyToOneMapping && null != ((ManyToOneMapping)mapping).getForeignKeyFields()){
    				((ManyToOneMapping)mapping).getForeignKeyFields().forEach(fk->{
    					fk.setName(fk.getName().toLowerCase());
    				});
    				
    			}else if (mapping instanceof OneToOneMapping && null != ((OneToOneMapping)mapping).getForeignKeyFields()){
    				((OneToOneMapping)mapping).getForeignKeyFields().forEach(fk->{
    					fk.setName(fk.getName().toLowerCase());
    				});
    			}else if(mapping instanceof ManyToManyMapping) {
    				((ManyToManyMapping)mapping).getTargetRelationKeyFields().forEach(target ->{
    					target.setName(target.getName().toLowerCase());
    				});
    				
    				((ManyToManyMapping)mapping).getSourceKeyFields().forEach(source ->{
    					source.setName(source.getName().toLowerCase());
    				});
    			}
    		});
    		
        }
    }

}
