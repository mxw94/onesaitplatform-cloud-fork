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
package com.minsait.onesait.platform.business.services.documentation.service.notebook;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.jline.utils.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ibm.icu.util.Calendar;
import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.business.services.documentation.service.notebook.dto.NotebookItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.notebook.dto.NotebooksComparation;
import com.minsait.onesait.platform.business.services.documentation.service.notebook.dto.NotebooksInfo;
import com.minsait.onesait.platform.config.model.Notebook;
import com.minsait.onesait.platform.config.services.notebook.NotebookService;

@Service
public class DocumentationNotebookServiceImpl implements DocumentationNotebookService {

	@Autowired
	private NotebookService notebookService;

	@Override
	public NotebooksInfo getNotebooksInfo(List<String> notebooksId, String userId) {

		NotebooksInfo notebooksInfo = new NotebooksInfo();
		List<Notebook> notebooks = new ArrayList<Notebook>();
		for (String id : notebooksId) {
			try {
				notebooks.add(notebookService.getNotebook(id));
			} catch (Exception e) {
				Log.info("Unable to get: " + id);
				Log.info(e);
			}
			
		}
		notebooksInfo.setCount(notebooksId.size());
		notebooksInfo.setNewNotebooks(getNewNotebooks(notebooks));
		notebooksInfo.setNotebooksUser(getNotebookUser(notebooks));
		List<NotebookItemInfo> list = new ArrayList<NotebookItemInfo>();
		for (Notebook notebook : notebooks) {
			try {
				list.add(getNotebookItemInfo(notebook));
			} catch (Exception e) {
				Log.info("Unable to get: " + notebook.getIdentification());
				Log.info(e);
			}
			
		}
		notebooksInfo.setNotebookItemInfo(list);
		return notebooksInfo;
	}

	private NotebookItemInfo getNotebookItemInfo(Notebook notebook) {

		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		NotebookItemInfo notebookItemInfo = new NotebookItemInfo();

		notebookItemInfo.setId(notebook.getId());
		notebookItemInfo.setIdentification(notebook.getIdentification());
		notebookItemInfo.setCreateAt(format.format(notebook.getCreatedAt()));
		notebookItemInfo.setUpdatedAt(format.format(notebook.getUpdatedAt()));
		notebookItemInfo.setVisible(notebook.isPublic());
		notebookItemInfo.setOwner(notebook.getUser().getUserId());
		return notebookItemInfo;
	}

	private List<IdentificatorCountDTO> getNotebookUser(List<Notebook> notebooks) {

		List<IdentificatorCountDTO> userNotebook = new ArrayList<IdentificatorCountDTO>();
		List<String> userIdList = new ArrayList<String>();

		for (Notebook notebook : notebooks) {
			if (userIdList.contains(notebook.getUser().getUserId())) {
				for (IdentificatorCountDTO obj : userNotebook) {
					if (obj.getIdentification().equals(notebook.getUser().getUserId())) {
						obj.setCount(obj.getCount() + 1);
					}
				}

			} else {
				IdentificatorCountDTO obj = new IdentificatorCountDTO();
				obj.setCount(1);
				obj.setIdentification(notebook.getUser().getUserId());
				userNotebook.add(obj);
			}
		}

		return userNotebook;
	}

	private int getNewNotebooks(List<Notebook> notebookslist) {

		int count = 0;
		Date date = new Date();

		for (Notebook notebook : notebookslist) {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);
			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(notebook.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}

		return count;
	}

	@Override
	public NotebooksComparation getNotebookComparation(JSONObject documentation1, JSONObject documentation2) {

		NotebooksComparation notebooksComparation = new NotebooksComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();

		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("notebooks")) {

				JSONObject notebooks = new JSONObject();
				notebooks = resourceObject.getJSONObject("notebooks");
				int notebooksCount = notebooks.getInt("count");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int notebooksCount2 = 0;
				JSONObject notebooks2 = new JSONObject();

				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("notebooks")) {
						notebooks2 = resourceObject2.getJSONObject("notebooks");
						notebooksCount2 = notebooks2.getInt("count");
					}
				}

				int finalNotebooksCount = notebooksCount - notebooksCount2;
				notebooksComparation.setNotebookCount(finalNotebooksCount);

				if (finalNotebooksCount > 0) {
					List<String> notebooksId = new ArrayList<String>();
					if (notebooks2.optJSONArray("notebookItemInfo") != null) {
						JSONArray notebooksArray = notebooks2.getJSONArray("notebookItemInfo");

						for (int i2 = 0; i2 < notebooksArray.length(); i2++) {
							JSONObject notebook = new JSONObject();
							notebook = notebooksArray.getJSONObject(i2);
							notebooksId.add(notebook.getString("id"));
						}
					}

					JSONArray notebooksArray2 = notebooks.getJSONArray("notebookItemInfo");
					List<String> newNotebooksdId = new ArrayList<String>();

					for (int i2 = 0; i2 < notebooksArray2.length(); i2++) {
						JSONObject notebook = new JSONObject();
						notebook = notebooksArray2.getJSONObject(i2);

						if (!notebooksId.contains(notebook.getString("id"))) {
							newNotebooksdId.add(notebook.getString("id"));
						}
					}
					List<NotebookItemInfo> list = new ArrayList<NotebookItemInfo>();
					
					for (String id : newNotebooksdId) {
						list.add(getNotebookItemInfo(notebookService.getNotebook(id)));
					}
					notebooksComparation.setNotebookItemInfo(list);
				}
			}
		}
		return notebooksComparation;
	}
}