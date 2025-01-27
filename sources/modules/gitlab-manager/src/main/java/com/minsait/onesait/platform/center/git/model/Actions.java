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
package com.minsait.onesait.platform.center.git.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@JsonInclude
@AllArgsConstructor
@NoArgsConstructor
public class Actions {
    //TODO está en minuscula y la ruta no está en camelCase porque al pasarlo al api de gitlab 
    //es necesario que este venga en minuscula y el otro con _ de separación, pensar como arreglarlo
    //enum Action {create, delete, move, update, chmod};
    //content es el contenido del fichero
    
    public enum Action {
        create,
        delete,
        move,
        update,
        chmod
        
    };
    
    private Action action;
    private String file_path;
    private String previous_path;
    private String content;
    
    @Builder.Default
    private String encoding="text";
    
    public String getEncoding() {
    	if(this.encoding.equals("")) {
    		this.encoding="text";
    	}
    	return this.encoding;
    }
    
    
    
}
