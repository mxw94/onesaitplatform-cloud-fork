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
package com.minsait.onesait.platform.business.services.documentation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ibm.icu.util.Calendar;
import com.minsait.onesait.platform.business.services.documentation.dto.GISInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.GISItemInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.business.services.documentation.dto.ViewerComparation;
import com.minsait.onesait.platform.config.model.Layer;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.Viewer;
import com.minsait.onesait.platform.config.services.gis.viewer.ViewerService;

@Service
public class DocumentationViewerServiceImpl implements DocumentationViewerService {

	@Autowired
	private ViewerService viewerService;

	@Override
	public GISInfo getViewerInfo(List<String> viewerId, String userId) {

		GISInfo gisInfo = new GISInfo();
		gisInfo.setCount(viewerId.size());
		gisInfo.setNewGIS(getNewGis(viewerId, userId));
		gisInfo.setPublicGIS(getPublicViewer(viewerId, userId));
		gisInfo.setPublicGIS(getPrivateViewer(viewerId, userId));
		gisInfo.setGISPerUser(getGISPerUser(viewerId, userId));
		gisInfo.setGISItemInfo(getGISItemInfo(viewerId, userId));

		return gisInfo;
	}

	private List<GISItemInfo> getGISItemInfo(List<String> viewerId, String userId) {

		List<GISItemInfo> gisItemInfoList = new ArrayList<GISItemInfo>();
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");

		for (String id : viewerId) {

			Viewer viewer = viewerService.getViewerById(id, userId);
			GISItemInfo gisItemInfo = new GISItemInfo();

			gisItemInfo.setId(id);
			gisItemInfo.setIdentification(viewer.getIdentification());
			gisItemInfo.setDescription(viewer.getDescription());
			gisItemInfo.setOwner(viewer.getUser().getUserId());
			gisItemInfo.setCreateAt(format.format(viewer.getCreatedAt()));
			gisItemInfo.setUpdatedAt(format.format(viewer.getUpdatedAt()));
			gisItemInfo.setVisible(viewer.isPublic());
			gisItemInfo.setTechnology(viewer.getBaseLayer().getTechnology());
			gisItemInfo.setBaseMap(viewer.getBaseLayer().getIdentification());

			List<String> layers = new ArrayList<String>();

			for (Layer layer : viewer.getLayers()) {
				layers.add(layer.getIdentification());
			}
			gisItemInfo.setLayersList(layers);
			gisItemInfoList.add(gisItemInfo);

		}

		return gisItemInfoList;
	}

	private List<IdentificatorCountDTO> getGISPerUser(List<String> viewerId, String userId) {

		List<IdentificatorCountDTO> userViewer = new ArrayList<IdentificatorCountDTO>();
		List<String> userIdList = new ArrayList<String>();
		List<String> userRepeated = new ArrayList<String>();

		for (String id : viewerId) {
			Viewer viewer = viewerService.getViewerById(id, userId);
			userIdList.add(viewer.getUser().getUserId());
		}

		for (String user : userIdList) {

			IdentificatorCountDTO identificatorCount = new IdentificatorCountDTO();
			int count = 0;
			for (String user2 : userIdList) {
				if (user.equals(user2)) {
					count++;
				}
			}
			if (!userRepeated.contains(user)) {
				userRepeated.add(user);
				identificatorCount.setCount(count);
				identificatorCount.setIdentification(user);
				userViewer.add(identificatorCount);
			}
		}
		userViewer = userViewer.stream().sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return userViewer;
	}

	private int getPrivateViewer(List<String> viewerId, String userId) {
		int count = 0;
		for (String id : viewerId) {

			Viewer viewer = viewerService.getViewerById(id, userId);

			if (!viewer.isPublic()) {
				count++;
			}

		}
		return count;
	}

	private int getPublicViewer(List<String> viewerId, String userId) {

		int count = 0;
		for (String id : viewerId) {

			Viewer viewer = viewerService.getViewerById(id, userId);

			if (viewer.isPublic()) {
				count++;
			}

		}
		return count;
	}

	private int getNewGis(List<String> viewerId, String userId) {

		int count = 0;
		Date date = new Date();

		for (String id : viewerId) {

			Viewer viewer = viewerService.getViewerById(id, userId);

			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);
			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(viewer.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}
		return count;
	}

	@Override
	public ViewerComparation getViewerComparation(JSONObject documentation1, JSONObject documentation2,
			User sessionUser) {

		ViewerComparation viewerComparation = new ViewerComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();

		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("viewer")) {

				JSONObject viewers = new JSONObject();
				viewers = resourceObject.getJSONObject("viewer");

				int viwersCount = viewers.getInt("count");
				int publicCount = viewers.getInt("publicGIS");
				int privateCount = viewers.getInt("privateGIS");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int viwersCount2 = 0;
				int publicCount2 = 0;
				int privateCount2 = 0;
				JSONObject viewers2 = new JSONObject();

				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("viewer")) {
						viewers2 = resourceObject2.getJSONObject("viewer");
						viwersCount2 = viewers2.getInt("count");
						publicCount2 = viewers2.getInt("publicGIS");
						privateCount2 = viewers2.getInt("privateGIS");
					}
				}

				int finalViewersCount = viwersCount - viwersCount2;
				int finalPublicCount = publicCount - publicCount2;
				int finalPrivateCount = privateCount - privateCount2;

				viewerComparation.setViewerCount(finalViewersCount);
				viewerComparation.setPublicViewer(finalPublicCount);
				viewerComparation.setPrivateViewer(finalPrivateCount);

				if (finalViewersCount > 0) {

					List<String> viewersId = new ArrayList<String>();
					if (viewers2.optJSONArray("gisitemInfo") != null) {
						JSONArray viewersArray = viewers2.getJSONArray("gisitemInfo");

						for (int i2 = 0; i2 < viewersArray.length(); i2++) {
							JSONObject viewer = new JSONObject();
							viewer = viewersArray.getJSONObject(i2);
							viewersId.add(viewer.getString("id"));
						}
					}

					JSONArray viewersArray2 = viewers.getJSONArray("gisitemInfo");

					List<String> newViewersId = new ArrayList<String>();

					for (int i2 = 0; i2 < viewersArray2.length(); i2++) {
						JSONObject viewer2 = new JSONObject();
						viewer2 = viewersArray2.getJSONObject(i2);

						if (!viewersId.contains(viewer2.getString("id"))) {
							newViewersId.add(viewer2.getString("id"));
						}
					}

					viewerComparation.setGISItemInfo(getGISItemInfo(newViewersId, sessionUser.getUserId()));
				}
			}
		}
		return viewerComparation;
	}
}