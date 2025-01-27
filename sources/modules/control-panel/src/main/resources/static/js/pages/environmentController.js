var EnvironmentController = function(){
	
	// DEFAULT PARAMETERS, VAR, CONSTS
	var APPNAME = 'onesait Platform Control Panel'; 
	var LIB_TITLE = 'Environment Controller';
	logControl = 1;
	var LANGUAGE = ['es'];
	var currentLanguage = ''; // loaded from template.	
	var internalLanguage = 'en';
	
	var modulename = "";
	var podname = "";
	var podstorage = "";
	
	// REDIRECT URL
	var navigateUrl = function(url){
		window.location.href = url; 
	}
		
	// INIT TEMPLATE ELEMENTS
	var initTemplateElements = function(){
		logControl ? console.log('initTemplateElements() -> resetForm') : '';
	}
	
	var createEditor = function(){
		if (editor==null){
			console.log('|--->   createEditor()');
			var container = document.getElementById('jsoneditor');	
			var options = {
				mode: 'text',
				theme: 'bootstrap3',
				required_by_default: true,
				modes: ['view'], // allowed modes
				error: function (err) {
					
					toastr.error(err.toString(),'');
					return false;
				},
				onChange: function(){
					
					console.log('se modifica el editor en modo:' + editor.mode + ' contenido: ' + editor.getText());
				}
			};
			editor = new jsoneditor.JSONEditor(container, options, "");
		}		
		
	}
		
	function initTable () {
		var languageJson = JSON.parse(environmentControllerJson.datatable_lang);
		if ( languageJson ){ $.extend( true, $.fn.dataTable.defaults, { language: languageJson }); }
		
		$('table').unbind('preDraw.dt');
		$('table').on('preDraw.dt', function() {
			$("body").click();
		});
		$('table').unbind('draw.dt');
		$('table').on('draw.dt', function() {
			$('.download-menu').parent().off('shown.bs.dropdown');
			$('.download-menu').parent().off('hide.bs.dropdown');
		
			$('.download-menu').unbind('shown.bs.dropdown');
		    $('.download-menu').parent().on('shown.bs.dropdown', function () {
				var $menu = $("ul", this);
		        offset = $menu.offset();
		        position = $menu.position();
		        $("#tablecontainerpopup").append($menu);
	
		      	$menu.css('position', 'absolute');
		        $menu.css('top', (offset.top-200) +'px');
		        $menu.css('left',(offset.left) +'px');
		        $menu.css('min-width', '100px');
		        $menu.show();
		        $(this).data("myDropdownMenu", $menu);
	       	});
	       	$('.download-menu').unbind('hide.bs.dropdown');
		    $('.download-menu').parent().on('hide.bs.dropdown', function () {
		        $(this).append($(this).data("myDropdownMenu"));
		        $(this).data("myDropdownMenu").removeAttr('style');
		    });
		});
		
		oTable = $('#environments').dataTable({
			"bAutoWidth": false
		});
		
		//SHOW/HIDE DATATABLE COLUMNS HANDLER
		$('input.toggle-vis').on('change', function (e) {
			e.preventDefault();
			// Get the column API object
			var column = $('#environments').DataTable().column($(this).attr('data-column'));
			// Toggle the visibility
			column.visible(!column.visible());
		});
	

		// SHOW/HIDE DATATABLES COLUMN INIT
		$('#divcreate').prepend($('#dataTable-vis-toggle'));
		$('#dataTable-vis-toggle').removeClass('hide');
		$('.dataTables_info').addClass('col-md-6 col-sm-6');
		$('.dataTables_length').addClass('col-md-6 col-sm-6');
		$('#environments_wrapper > div:nth-child(3)').addClass('table-scrollable table-scrollable-borderless');
		$('#environments_wrapper > div:nth-child(3) > div.col-md-5.col-sm-5').append($('.dataTables_length'));
	
		$('#search-on-title').append($('.dataTables_filter > label > input'));
		$('#search-on-title > input').removeClass('input-xsmall')
		$('#environments_wrapper > div:nth-child(1)').hide();
	
		$('.dataTables_paginate').attr('style', 'float:right !important');

		$('#dataTable-vis-toggle').hide();
		
		$("#contenedor-tabla-outside").removeClass("hidden");
	}
	
	function reloadFragment () {
		$('#tablecontainerpopup > ul:first').remove();
		$('#environment-kpis-fragment').load(environmentControllerJson.apiPath + "/getkpis");
		$('#environment-list-fragment').load(environmentControllerJson.apiPath + "/getdeploymentlist",
			function(data) {
				var selectedPage = oTable.fnPagingInfo().iPage;
				var filter = $('#search-on-title').find('input:first').val();
				$('#search-on-title').find('input:first').remove();
				initTable ();
				oTable.filter(filter);
				oTable.fnPageChange(selectedPage);
				$('#search-on-title').find('input:first').val(filter).keyup();
			}
		);
	}
	
	function startEnvironmentConfirm(deploymentName) {
		HeaderController.deleteStandardActionConfirmationDialog(
			"", environmentControllerJson.close, environmentControllerJson.start_module, 
			environmentControllerJson.messages.startConfirm, deploymentName, "",
			function(){
				scaleEnvironment(deploymentName, '1');
			}
		)
	}

	function stopEnvironmentConfirm(deploymentName) {
		HeaderController.deleteStandardActionConfirmationDialog(
			"", environmentControllerJson.close, environmentControllerJson.stop_module, 
			environmentControllerJson.messages.stopConfirm, deploymentName, "",
			function(){
				scaleEnvironment(deploymentName, '0');
			}
		)
	}
	
	function resumeEnvironment(deploymentName) {
		fetch(environmentControllerJson.apiPath + '/resume/' + deploymentName, {
			method: 'GET',
			headers: {
				'Content-Type': 'application/json'
			}})
			.then(response => {
				if (!response.ok) {
					toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.startFailed);
					console.error(environmentControllerJson.errors.startFailed);
				} else {
					toastr.info(environmentControllerJson.messages.operationInProgress,headerReg.informacion);
				}

			})
			.catch(error => {
				toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.startError);
				console.error(environmentControllerJson.errors.startError, error);
			});
	}

	function pauseEnvironment(deploymentName) {
		fetch(environmentControllerJson.apiPath + '/pause/' + deploymentName, {
			method: 'GET',
			headers: {
				'Content-Type': 'application/json'
			}})
			.then(response => {
				if (!response.ok) {
					toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.stopFailed);
					console.error(environmentControllerJson.errors.stopFailed);
				} else {
					toastr.info(environmentControllerJson.messages.operationInProgress,headerReg.informacion);
				}

			})
			.catch(error => {
				toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.stopError);
				console.error(environmentControllerJson.errors.stopError, error);
			});
	}
	
	function restartEnvironmentConfirm(deploymentName) {
		HeaderController.deleteStandardActionConfirmationDialog(
			"", environmentControllerJson.close, environmentControllerJson.restart_module, 
			environmentControllerJson.messages.restartConfirm, deploymentName,	"",
			function(){
				restartEnvironment(deploymentName);
			}
		)
	}

	function restartEnvironment(deploymentName) {
		// Lógica para reiniciar el módulo
		fetch(environmentControllerJson.apiPath + "/restart/" + deploymentName, {
			method: "GET",
			headers: {
				"Content-Type": "application/json"
			}})
			.then(response => {
				if (!response.ok) {
					toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.restartFailed);
					console.error(environmentControllerJson.errors.restartFailed + `: ${response.statusText}`);
				} else {
					toastr.info(environmentControllerJson.messages.operationInProgress,headerReg.informacion);
				}
			})
			.catch(error => {
				toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.restartError);
				console.error(environmentControllerJson.errors.restartError, error);
			});
	}
	
	function updateEnvironmentConfirm (deploymentName){		
		clearInterval(timeInterval);
		var Content = '<div class="inline font-xs"> ' + environmentControllerJson.messages.updateConfirm + '</div><br><br>' + 
			'<span style="margin-right: 10px;">' + environmentControllerJson.messages.updateConfirmImage + '</span>' +'<input id="id_image" class="form-control" style="text-align: right;" value="" name="id_image">' +
			'<span></span>';

		$.confirm({
			title: deploymentName,
			theme: 'light',			
			columnClass: 'medium',
			content: Content,
			draggable: true,
			dragWindowGap: 100,
			backgroundDismiss: true,
			buttons: {
				close: {
					text: environmentControllerJson.close,
					btnClass: 'btn btn-outline blue dialog',
					action: function (){
						timeInterval = setInterval(EnvironmentController.reloadFragment, 10000);
					} //GENERIC CLOSE.		
				},
				remove: {
					text: environmentControllerJson.update_module,
					btnClass: 'btn btn-primary',
					action: function(){
						if ($('#id_image').val()!=""){
							updateEnvironment(deploymentName, $('#id_image').val());
						} else {
							toastr.error(messagesForms.operations.genOpError, environmentControllerJson.messages.updateConfirmError);
						}
						timeInterval = setInterval(EnvironmentController.reloadFragment, 10000);
					}
				}
			}
		});
	}

	function updateEnvironment(deploymentName, imageId) {
		// Lógica para actualizar el módulo
		fetch(environmentControllerJson.apiPath + "/updateImage/" + deploymentName , {
			method: "GET",
			headers: {
				"Content-Type": "application/json",
				"image": imageId
			},
			data: { 
				image: imageId
			}})	
			.then(response => {
				if (!response.ok) {
					toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.updateFailed);
					console.error(environmentControllerJson.errors.updateFailed + `: ${response.statusText}`);
				} else {
					toastr.info(environmentControllerJson.messages.operationInProgress,headerReg.informacion);
				}
			})
			.catch(error => {
				toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.updateError);
				console.error(environmentControllerJson.errors.updateError, error);
			});
	}
	
	function scaleEnvironmentConfirm (deploymentName){		
		clearInterval(timeInterval);
		var Content = '<div class="inline font-xs"> ' + environmentControllerJson.messages.scaleConfirm + '</div><br><br>' + 
			'<span style="margin-right: 10px;">' + environmentControllerJson.messages.scaleConfirmPods + '</span>' +'<input id="id_scale" class="form-control input-mini" style="text-align: right;" type="number" min="0" max="10" value="1" name="id_scale">' +
			'<span></span>';

		$.confirm({
			title: deploymentName,
			theme: 'light',			
			columnClass: 'medium',
			content: Content,
			draggable: true,
			dragWindowGap: 100,
			backgroundDismiss: true,
			buttons: {
				close: {
					text: environmentControllerJson.close,
					btnClass: 'btn btn-outline blue dialog',
					action: function (){
						timeInterval = setInterval(EnvironmentController.reloadFragment, 10000);
					} //GENERIC CLOSE.		
				},
				remove: {
					text: environmentControllerJson.scale_module,
					btnClass: 'btn btn-primary',
					action: function(){
						if ($('#id_scale').val()!=""){
							scaleEnvironment(deploymentName, $('#id_scale').val());
						} else {
							toastr.error(messagesForms.operations.genOpError, environmentControllerJson.messages.scaleConfirmError);
						}
						timeInterval = setInterval(EnvironmentController.reloadFragment, 10000);
					}
				}
			}
		});
	}

	function scaleEnvironment(deploymentName, pods) {
		// Lógica para reiniciar el módulo
		fetch(environmentControllerJson.apiPath + "/scale/" + deploymentName + "/" + pods, {
			method: "GET",
			headers: {
				"Content-Type": "application/json"
			}})
			.then(response => {
				if (!response.ok) {
					toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.scaleFailed);
					console.error(environmentControllerJson.errors.scaleFailed + `: ${response.statusText}`);
				} else {
					toastr.info(environmentControllerJson.messages.operationInProgress,headerReg.informacion);
				}
			})
			.catch(error => {
				toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.scaleError);
				console.error("environmentControllerJson.errors.scaleError", error);
			});
	}
	
	function loadConfigDialog (modulename){
		$('#deployment-detail-fragment').load(environmentControllerJson.apiPath + "/getdeployment/" + modulename,
			function(data) {
				clearInterval(timeInterval);
				$('#dialog-config').modal('toggle');
			}
		);
	}
	
	function showLogDialog (modulename){
		$('#deployment-logs-fragment').load(environmentControllerJson.apiPath + "/getpods/" + modulename,
			function(data) {
				clearInterval(timeInterval);

				$('#logsModuleTitle').text(environmentControllerJson.logs_dialog_title + " (" + modulename + ")");
		
				$('#dialog-logs').modal('toggle');
			}
		);
	}
	
	function reloadLog(){
		logreloading = true;
		if (refreshlogmode == "STANDARD"){
			tailLog("/tailplatformstandardlog/", pod);
		} else if (refreshlogmode == "PLATFORM"){
			tailLog("/tailplatformlog/", podname);
		} else if (refreshlogmode == "LOGFILE"){
			tailPodLog(logfilenamecomponent)
		}
	}
	
	function tailPlatformStandardLog(podid) {
		refreshlogmode = "STANDARD";
		pod=podid;
		tailLog("/tailplatformstandardlog/", pod);
	}
	
	function tailPlatformLog() {
		refreshlogmode = "PLATFORM";
		tailLog("/tailplatformlog/", podname);
	}
	
	function tailLog(url, pod) {
		$('#pulse').removeClass("hide");
		// Lógica para obtener logs de plataforma
		clearInterval(timeInterval);
		fetch(environmentControllerJson.apiPath + url + pod + "/" , {
			method: "GET",
			headers: {
				"Content-Type": "application/json"
			}})
			.then(response => {
				if (!response.ok) {
					$('#pulse').addClass("hide");
					toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.logdisplayError);
					console.error("environmentControllerJson.errors.logdisplayError", error);
				} else {
					response.text().then(function (text) {
						$('#pulse').addClass("hide");
						if (editor ==null){
							createEditor(); 
						}
						$('#jsoneditor').attr('data-loaded', true);
						editor.setText(text); 
						editor.setMode('text');
						if (!logreloading){
							$('#dialog-tail').modal('toggle');
						}
					});
				}
			})
			.catch(error => {
				$('#pulse').addClass("hide");
				toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.logdisplayError);
				console.error("environmentControllerJson.errors.logdisplayError", error);
			});
	}
	
	function tailPodLog(logfilenamecomponentid) {
		logfilenamecomponent=logfilenamecomponentid;
		refreshlogmode = "LOGFILE";
		$('#pulse').removeClass("hide");
		var filename = logfilenamecomponent.closest('tr').getAttribute("data-filename");
		podstorage = $('#podstoragepath').val();
		
		// Lógica para obtener logs de un pod generico
		clearInterval(timeInterval);
    	var params = {pod:podname, path:podstorage, logfilename:filename};

		fetch(environmentControllerJson.apiPath + "/taillog" + '?' + ( new URLSearchParams( params ) ).toString(), {
			method: "GET",
			headers: {
				"Content-Type": "application/json"
			}})
			.then(response => {
				if (!response.ok) {
					$('#pulse').addClass("hide");
					toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.logdisplayError);
					console.error("environmentControllerJson.errors.logdisplayError", error);
				} else {
					response.text().then(function (text) {
						$('#pulse').addClass("hide");
						if (editor ==null){
							createEditor(); 
						}
						$('#jsoneditor').attr('data-loaded', true);
						editor.setText(text); 
						editor.setMode('text');
						if (!logreloading){
							$('#dialog-tail').modal('toggle');
						}
					});
				}
			})
			.catch(error => {
				$('#pulse').addClass("hide");
				toastr.error(messagesForms.operations.notification, environmentControllerJson.messages.logdisplayError);
				console.error("environmentControllerJson.errors.logdisplayError", error);
			});
	}
	
	function downloadPlatformLog() {
		toastr.info(messagesForms.operations.notification, environmentControllerJson.messages.downloadInProgress);
		window.location= environmentControllerJson.apiPath + "/download/platformlog?podname=" + podname;
	}
	
	function downloadLog(logfilenamecomponent) {
		toastr.info(messagesForms.operations.notification, environmentControllerJson.messages.downloadInProgress);
		podstorage = $('#podstoragepath').val();
		var filename = logfilenamecomponent.closest('tr').getAttribute("data-filename");
		window.location= environmentControllerJson.apiPath + "/download/log?pod=" + podname + "&path=" + encodeURIComponent(podstorage) + "&logfilename=" + filename;
	}
	
	function showFilesLogPanel (podcomponent){
		if (podcomponent!=null){
			modulename = podcomponent.getAttribute("data-modulename");
			podname = podcomponent.getAttribute("data-podname");
			podstorage = podcomponent.getAttribute("data-podstorage");
			if (podstorage != null && podstorage!=""){
				$("#podstoragepath").val(podstorage);
				$("#downloadplatformlog").show();
				$("#tailplatformlog").show();
				loadFileLogs();
			} else {
				$("#podstoragepath").val(podstorage);
				$("#downloadplatformlog").hide();
				$("#tailplatformlog").hide();
			}
			$('#pathconfigurationpanel').show();
		}
	}
	
	function loadFileLogs(){
		$('#pulse').removeClass("hide");
		
		$('#logfilestable > tbody').empty();
		podstorage = $('#podstoragepath').val();
		if (podstorage==null || podstorage.trim()==""){
			toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.logpathError);
			console.error("environmentControllerJson.errors.logpathError", error);
			$('#pulse').addClass("hide");
		} else {
			fetch(environmentControllerJson.apiPath + "/storage/logfiles?"+ new URLSearchParams({pod: podname, path: podstorage}), {
				method: "POST",
				headers: {
					"Content-Type": "application/json"
				}})
				.then(response => {
					if (!response.ok) {
						toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.logaccessError);
						console.error("environmentControllerJson.errors.logaccessError", error);
						$('#pulse').addClass("hide");
					} else {
						response.text().then(function (text) {
							var textfiles = text.substr(1,text.length-2);
							if (textfiles.length<4){
								toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.logaccessError);
								console.error("environmentControllerJson.errors.logaccessError", error);
							} else {
								var arrayfiles = textfiles.split(",").map(function(file) {
								    return file.replace(/-/g, ""); 
								});
								var podnamePart = podname.split(/[-.]/)[0].replace(/service/g, "");  
								var filteredFiles = textfiles.split(",").filter(function(file) {		   
								    return file.replace(/-/g, "").includes(podnamePart);  
								});
								filteredFiles.forEach((filename) => addFileRow(filename.substring(1,filename.length-1)));
								$('#logfilespanel').show();
							}
							$('#pulse').addClass("hide");
						});
					}
				})
				.catch(error => {
					toastr.error(messagesForms.operations.genOpError, environmentControllerJson.errors.logaccessError);
					console.error("environmentControllerJson.errors.logaccessError", error);
					$('#pulse').addClass("hide");
				});
		}
	}
	
	function addFileRow(filename) {
		$('#logfilestable > tbody')
			.append(
				'<tr data-modulename="'	+ modulename
					+ '" data-podname="' + podname
					+ '" data-path="' + podstorage
					+ '" data-filename="' + filename							
					+ '"><td>'
					+ filename
					+ '</td><td class="icon" style="white-space: nowrap"><div class="grupo-iconos"><span class="btn btn-xs btn-no-border icon-on-table color-blue tooltips" data-container="body" data-placement="bottom" title="' 
					+  environmentControllerJson.display_log + '" data-original-title="' +  environmentControllerJson.display_log 
					+ '" onclick="EnvironmentController.tailPodLog(this)"><i class="icon-file margin-bottom-5 margin-top-4" style="font-size: 15px;" ></i></span><span class="btn btn-xs btn-no-border icon-on-table color-blue tooltips" data-container="body" data-placement="bottom" title="' 
					+  environmentControllerJson.download_log + '" data-original-title="' +  environmentControllerJson.download_log
					+ '" onclick="EnvironmentController.downloadLog(this)"><i class="icon-download margin-bottom-5 margin-top-4" style="font-size: 15px; margin-right: 4px;"></i></span></div></tr>');
	}
		
	// CONTROLLER PUBLIC FUNCTIONS
	return{
		// LOAD() JSON LOAD FROM TEMPLATE TO CONTROLLER
		load: function(Data) { 
			logControl ? console.log(LIB_TITLE + ': load()') : '';
		},
		
		// INIT() CONTROLLER INIT CALLS
		init: function(){
			logControl ? console.log(LIB_TITLE + ': init()') : '';
			initTemplateElements();
		},
		
		initTable: function(){
			logControl ? console.log(LIB_TITLE + ': initTable()') : '';
			initTable();
		},
		
		reloadFragment: function(){
			logControl ? console.log(LIB_TITLE + ': reloadFragment()') : '';
			reloadFragment();
		},
		
		// REDIRECT
		go: function(url){
			logControl ? console.log(LIB_TITLE + ': go()') : '';	
			navigateUrl(url); 
		},
		
		startEnvironmentConfirm: function(deploymentName) {
			startEnvironmentConfirm(deploymentName);
		},
		
		stopEnvironmentConfirm: function(deploymentName) {
			stopEnvironmentConfirm(deploymentName);
		},
		
		restartEnvironmentConfirm: function(deploymentName) {
			restartEnvironmentConfirm(deploymentName);
		},
		
		updateEnvironmentConfirm: function(deploymentName) {
			updateEnvironmentConfirm(deploymentName);
		},
		
		scaleEnvironmentConfirm: function(deploymentName) {
			scaleEnvironmentConfirm(deploymentName);
		},
		
		scaleEnvironment: function(deploymentName, pods) {
			scaleEnvironment(deploymentName, pods);
		},
		
		loadConfig: function(modulename) {
			loadConfigDialog(modulename);
		},
		
		showLogDialog: function(modulename) {
			showLogDialog(modulename);
		},
		
		tailPlatformStandardLog: function(podname) {
			tailPlatformStandardLog(podname);
		},
		
		tailPlatformLog: function(podname) {
			tailPlatformLog(podname);
		},

		tailPodLog: function(logfilecomponent) {
			tailPodLog(logfilecomponent);
		},
		
		reloadLog: function (){
			reloadLog();
		},

		downloadPlatformLog: function() {
			downloadPlatformLog();
		},
		
		downloadLog: function(logfilecomponent) {
			downloadLog(logfilecomponent);
		},
		
		showFilesLogPanel: function(podcomponent){
			showFilesLogPanel(podcomponent)
		},
		
		loadFileLogs: function(){
			loadFileLogs()
		}
	};
	
}();


//AUTO INIT CONTROLLER WHEN READY
jQuery(document).ready(function() {	
	// LOADING JSON DATA FROM THE TEMPLATE (CONST, i18, ...)
	EnvironmentController.load(environmentControllerJson);			
	// AUTO INIT CONTROLLER.
	EnvironmentController.init();
	
});