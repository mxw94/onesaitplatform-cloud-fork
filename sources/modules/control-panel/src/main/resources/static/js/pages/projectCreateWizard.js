var ProjectCreateWizardController = function() {
	var LIB_TITLE = 'Menu Controller';
	var logControl = 1;
	var form1 = $('#project_wizard_create_form');
	var authorizationsArr = [];
	var authorizationsIds = []; // get authorizations ids for actions
	var mountableModel = $('#app_autthorizations').find('tr.authorization-model')[0].outerHTML;
	$('#hasImage').val(true);
	var wizardStep = 1;
	var selectedRealm = '';
	var projectNameVar = '';
	var hideInfo = true;
	var hideInfo2 = true;
	var hideInfo3 = true;
	var hideInfo4 = true;
	
	var initTemplateElements = function() {
		var csrf_header = headerReg.csrfHeaderName;
		var csrf_value = headerReg.csrfToken;
		$.ajaxSetup({'headers': {
		       [csrf_header]: csrf_value
		}});
		
		$('#resource-identification-filter').keypress(function(e) {
		    if(e.which == 13) {
		        getResourcesFiltered();
		    }
		});

		$('#check-realm').on('change', function() {
			var useRealm = $('#check-realm').is(':checked');

			if (!useRealm) {
				$('#platform-users').removeClass('hide');
				$('#platform-users-header').removeClass('hide');
				$('#realms-select').addClass('hide');
				$('#alert-realm').addClass('hide');
				$('#create-realm').addClass('hide');
				$('#platform-users-table').addClass('col-md-9');
				$('#platform-users-table').removeClass('col-md-12');
			} else {
				$('#platform-users').addClass('hide');
				$('#platform-users-header').addClass('hide');
				$('#realms-select').removeClass('hide');
				$('#alert-realm').removeClass('hide');
				$('#create-realm').removeClass('hide');
				$('#platform-users-table').addClass('col-md-12');
				$('#platform-users-table').removeClass('col-md-9');
			}

		});
		
		// INPUT MASK FOR project identification allow only letters, numbers and -_
		$("#project-name").inputmask({ regex: "[a-zA-Z0-9_-]*", greedy: false });
		
		// Reset form
		$('#resetBtn').on('click', function() {
			cleanFields('project_wizard_create_form');
		});
		
		$('input,textarea,select:visible').filter('[required]').bind('blur', function (event) { // fires on every blur
			$('.form').validate().element('#' + event.target.id);                // checks form for validity
		});
		
		$('.selectpicker').filter('[required]').parent().on('blur', 'div', function(event) {
			if (event.currentTarget.getElementsByTagName('select')[0]){
				$('.form').validate().element('#' + event.currentTarget.getElementsByTagName('select')[0].getAttribute('id'));
			}
		})
		
		// general inf tab control
		$(".option a[href='#tab_datos']").on("click", function(e) {
	        $('.tabContainer').find('.option').removeClass('active');
	        $('#tab-datos').addClass('active');
	    });
	    
		// general template/schema tab control
		$(".option a[href='#tab_realms']").on("click", function(e) {
	        $('.tabContainer').find('.option').removeClass('active');
	        $('#tab-realms').addClass('active');
	    });
	    
	    // adv resources tab control
		$(".option a[href='#tab_resources']").on("click", function(e) {
	        $('.tabContainer').find('.option').removeClass('active');
	        $('#tab-resources').addClass('active');
	    });
	    
	      // adv webproject tab control
		$(".option a[href='#tab_webproject']").on("click", function(e) {
	        $('.tabContainer').find('.option').removeClass('active');
	        $('#tab-webproject').addClass('active');
	    });
	    
	    // general inf tab control
		$(".wizard-option a[href='#tab_datos']").on("click", function(e) {
			 if ($(this).hasClass("disabled")) {
				e.preventDefault();
				return false;
		  } else {
		        $('.wizardContainer').find('.wizard-option').removeClass('active');
		        $('#tab-datos').addClass('active');
			
				$('#continueBtn').removeClass('hide');
				$('#createWizardBtn').addClass('hide');
				if($('#stepOneCheckbox').next('.wizard-success-step').length ==1){
					$('#continueBtn').prop('disabled', true);
				} else {
					$('#continueBtn').prop('disabled', false);
				}	
				wizardStep = 1;
			}
	    });
	    
		$(".wizard-option a[href='#tab_realms']").on("click", function(e) {
			 if ($(this).hasClass("disabled")) {
				e.preventDefault();
				return false;
		  } else {
	        $('.wizardContainer').find('.wizard-option').removeClass('active');
	        $('#tab-realms').addClass('active');
	        
			$('#continueBtn').removeClass('hide');
			$('#createWizardBtn').addClass('hide');
			if($('#stepTwoCheckbox').next('.wizard-success-step').length ==1){
				$('#continueBtn').prop('disabled', true);
			} else {
				$('#continueBtn').prop('disabled', false);
			}					
			
			wizardStep = 2;
		  }
		});
		
		$(".wizard-option a[href='#tab_resources']").on("click", function(e) {
			 if ($(this).hasClass("disabled")) {
				e.preventDefault();
				return false;
			  } else {
		        $('.wizardContainer').find('.wizard-option').removeClass('active');
		        $('#tab-resources').addClass('active');
		        
				$('#continueBtn').removeClass('hide');
				$('#createWizardBtn').addClass('hide');
				if($('#stepThreeCheckbox').next('.wizard-success-step').length ==1){
					$('#continueBtn').prop('disabled', true);
					$('.deleteResourceBtn').prop('disabled', true);
					$('#assignResourceBtn').prop('disabled', true);
					$('#createResourceBtn').prop('disabled', true);
					wizardStep = 3;
				} else {
					$('#continueBtn').prop('disabled', false);
				}		
			  }
		});
		
		$(".wizard-option a[href='#tab_webproject']").on("click", function(e) {
			 if ($(this).hasClass("disabled")) {
				e.preventDefault();
				return false;
		  } else {
	        $('.wizardContainer').find('.wizard-option').removeClass('active');
	        $('#tab-webproject').addClass('active');
	        
			$('#continueBtn').removeClass('hide');
			$('#createWizardBtn').addClass('hide');
			if($('#stepFourCheckbox').next('.wizard-success-step').length ==1){
				$('#continueBtn').prop('disabled', true);
				wizardStep = 4;
			} else {
				$('#continueBtn').prop('disabled', false);
			}					
			
		  }
		});
		
		// adv settings tab control
		$(".wizard-option a[href='#tab_confirmation']").on("click", function(e) {
		  if ($(this).hasClass("disabled")) {
			e.preventDefault();
			return false;
		  } else {
			$('.wizardContainer').find('.wizard-option').removeClass('active');
	        $('#tab-webproject').addClass('active');
		  }
	    });
		// Reset form
		$('#continueBtn').on('click',function(e){
			e.preventDefault();
			wizardStepContinue();
		});	
		
		$('input,textarea,select:visible').filter('[required]').bind('blur', function (event) { // fires on every blur
			$('.form').validate().element('#' + event.target.id);                // checks form for validity
		}).on('keyup', function(){
				manageWizardStep();
		});
		
		checkIfWizardBacks();
	}
		
	var handleValidation = function() {
		
		logControl ? console.log('handleValidation() -> ') : '';
        // for more info visit the official plugin documentation: 
        // http://docs.jquery.com/Plugins/Validation
		
		// set current language
		currentLanguage = currentLanguage || LANGUAGE;
		
        form1.validate({
            errorElement: 'span', //default input error message container
            errorClass: 'help-block help-block-error', // default input error message class
            focusInvalid: false, // do not focus the last invalid input
            ignore: ":hidden:not('.selectpicker, .hidden-validation')", // validate all fields including form hidden input but not selectpicker
			lang: currentLanguage,
			// validation rules
            rules: {
            	identification:	{required: true, minlength: 5},
            	description: {required: true, minlength: 5}
            },
            messages: {
            },
            invalidHandler: function(event, validator) { //display error alert on form submit
            	toastr.error(messagesForms.validation.genFormError,'');
            },
            errorPlacement: function(error, element) {
                if 		( element.is(':checkbox'))	{ error.insertAfter(element.closest(".md-checkbox-list, .md-checkbox-inline, .checkbox-list, .checkbox-inline")); }
				else if ( element.is(':radio'))		{ error.insertAfter(element.closest(".md-radio-list, .md-radio-inline, .radio-list, .radio-inline")); }
				else { error.insertAfter(element); }
            },
            highlight: function(element) { // hightlight error inputs
                $(element).closest('.form-group').addClass('has-error'); 
            },
            unhighlight: function(element) { // revert the change done by hightlight
                $(element).closest('.form-group').removeClass('has-error');
            },
            success: function(label) {
                label.closest('.form-group').removeClass('has-error');
            },
			// ALL OK, THEN SUBMIT.
            submitHandler: function(form) {				
            }
        });
    }
    

	// CLEAN FIELDS FORM
	var cleanFields = function(formId) {
		logControl ? console.log('cleanFields() -> ') : '';

		// CLEAR OUT THE VALIDATION ERRORS
		$('#' + formId).validate().resetForm();
		$('#' + formId).find(
				'input:text, input:password, input:file, select, textarea')
				.each(function() {
					// CLEAN ALL EXCEPTS cssClass "no-remote" persistent fields
					if (!$(this).hasClass("no-remove")) {
						$(this).val('');
					}
				});

		// CLEAN ALERT MSG
		$('.alert-danger').hide();

		// CLEAN ROLES
		$("#datamodel_properties tbody tr").each(
				function(tr) {
					$("#roleName").append(this.dataset.rolename);
					$("#roleDescription").append(this.dataset.roledescription);
					this.remove();

				});

		$("#parameter_roles").val('');
		$('#parameter_users').val('');
		$('#parameter_associations').val('');
		
		// CLEANING SELECTs
		$(".selectpicker").each(function(){
			$(this).val( '' );
			$(this).selectpicker('deselectAll').selectpicker('refresh');
		});

		// CLEANING CHECKS
		$('input:checkbox').not('.no-remove').removeAttr('checked');

		// CLEANING tagsinput
		$('.tagsinput').tagsinput('removeAll');
		$('.tagsinput').prev().removeClass('tagsinput-has-error');
		$('.tagsinput').nextAll('span:first').addClass('hide');

	}
	
	//Función para enlazar la aplicación web a la aplicación creada por el usuario de sesión 
	// o creada a partir del usuario creado en la primera pantalla
/*	var addWebProjectWizard = function() {
		var webProject = $('#webprojects').val();
		//let username = ??????
		if(webProject != '' && username != '') {
			//se necesita pasar si o si el username (como me traigo el de sesión?????)
			fetch(`/controlpanel/api/projects/wizard/` + projectName + `/webproject/` + webProject + `/user/` + username, 
				{
					method: 'POST',
					headers: {"Content-type": "application/json"}	
				})
			.catch(error => {
				toastr.error(messagesForms.operations.genOpError,error.message);
	        });
		} else {
			toastr.error(messagesForms.operations.genOpError,'');
		}
		if (webProject != '') {
			$("#link-webproject-model").load(
					'/controlpanel/projects/addwebproject', {
						'webProject' : webProject,
						'project' : projectNameVar
					}, function() {
						refreshSelectpickers();
						toastr.success(messagesForms.operations.genOpSuccess,'');
					});
		} else {
			toastr.error(messagesForms.operations.genOpError,'');
		}

	}*/

	//Des-enlazar la aplicación web de la aplicación
	/*var removeWebProjectWizard = function() {

		$("#link-webproject-model").load(
				'/controlpanel/projects/removewebproject', {
					'project' : projectNameVar
				}, function() {
					refreshSelectpickers();
					toastr.success(messagesForms.operations.genOpSuccess,'');
				});

	}

	var refreshSelectpickers = function() {
		$('#realms').selectpicker();
		$('#users').selectpicker();
		$('#webprojects').selectpicker();
		$('.select-modal').selectpicker();
		$('#check-realm').on('change', function() {
			var useRealm = $('#check-realm').is(':checked');

			if (!useRealm) {
				$('#platform-users').removeClass('hide');
				$('#platform-users-header').removeClass('hide');
				$('#realms-select').addClass('hide');
				$('#platform-users-table').addClass('col-md-9');
				$('#platform-users-table').removeClass('col-md-12');
			} else {
				$('#platform-users').addClass('hide');
				$('#platform-users-header').addClass('hide');
				$('#realms-select').removeClass('hide');
				$('#platform-users-table').addClass('col-md-12');
				$('#platform-users-table').removeClass('col-md-9');
			}

		});
		$('.tooltips').tooltip();
	}*/

	var sortHTML = function(id, sel, sortvalue){
		  var a, b, i, ii, y, bytt, v1, v2, cc, j;
		  a = $(id);
		  for (i = 0; i < a.length; i++) {
		    for (j = 0; j < 2; j++) {
		      cc = 0;
		      y = 1;
		      while (y == 1) {
		        y = 0;
		        b = a[i].querySelectorAll(sel);
		        for (ii = 0; ii < (b.length - 1); ii++) {
		          bytt = 0;
		          if (sortvalue) {
		            v1 = b[ii].querySelector(sortvalue).children[1].value;
		            v2 = b[ii + 1].querySelector(sortvalue).children[1].value;
		          } else {
		            v1 = b[ii].innerText;
		            v2 = b[ii + 1].innerText;
		          }
		          v1 = v1.toLowerCase();
		          v2 = v2.toLowerCase();
		          if ((j == 0 && (v1 > v2)) || (j == 1 && (v1 < v2))) {
		            bytt = 1;
		            break;
		          }
		        }
		        if (bytt == 1) {
		          b[ii].parentNode.insertBefore(b[ii + 1], b[ii]);
		          y = 1;
		          cc++;
		        }
		      }
		      if (cc > 0) {break;}
		    }
		  }
	}
	
	var showGenericErrorDialog= function(dialogTitle, dialogContent){		
		logControl ? console.log('showErrorDialog()...') : '';
		var Close = headerReg.btnCancelar;

		// jquery-confirm DIALOG SYSTEM.
		$.confirm({
			title: dialogTitle,
			theme: 'light',
			content: dialogContent,
			draggable: true,
			dragWindowGap: 100,
			backgroundDismiss: true,
			buttons: {				
				close: {
					text: Close,
					btnClass: 'btn btn-outline blue dialog',
					action: function (){} //GENERIC CLOSE.		
				}
			}
		});			
	}
	var reader = new FileReader();
	reader.onload = function (e) {
        $('#showedImgPreview').attr('src', e.target.result);
       
    }
	 function validateImgSize() {
        if ($('#image').prop('files') && $('#image').prop('files')[0].size>60*1024){
        	showGenericErrorDialog('Error', projectCreateJson.project_image_error);
        	$("#image").val(null);
        	$('#showedImg').val("");
        	$('#hasImage').val(false);
			$('#showedImgPreview').attr('src','/controlpanel/img/DASHBOARD.png');
         } else if ($('#image').prop('files')) {
        	 reader.readAsDataURL($("#image").prop('files')[0]);	        	 
         }
    }
	    
	//Enlazar un realm a la aplicación que estamos creando 
	var setRealm = function() {
		var csrf_value = $("meta[name='_csrf']").attr("content");
		var csrf_header = $("meta[name='_csrf_header']").attr("content"); 
		
		var realm = $("#realms").val();
		if (realm != '') {
			let projectName = $('#projectname').val();
			fetch(`/controlpanel/api/projects/` + projectName + `/realm/` + realm,
				{
				  method: 'POST',
				  headers: {"Content-type": "application/json",
				  			[csrf_header]: csrf_value}
				}
			).then(response => {
					var res;
				try {
					JSON.parse(response);
					res = response.json();
				} catch(e){
					res =  response.text();
				}
				return res;
			})
			.then(data => {
				try {
					JSON.parse(data);
				} catch(e){
					throw new Error(data);
				}
				
				$('#apprealm').prop('disabled', true);
				$('#realms').prop('disabled', true);
				$('#linkRealmBtn').addClass('hide');
				$('#unsetRealmBtn').removeClass('hide');
				toastr.success(messagesForms.operations.genOpSuccess,'');
				wizardStepForward();
				selectedRealm = realm;
			})
			.catch(error => {
				toastr.error(messagesForms.operations.genOpError,error.message);
                });
		} else {
			toastr.info(projectCreateJson.validations.selectRealm,'');
		}
	}
	
	//Desenlazar realm a la aplicación que se está creando
	var unsetRealm = function() {
		var realm = $("#realms").val();
		if (realm != null && realm != '') {
			let projectName = $('#projectname').val();
			fetch(`/controlpanel/api/projects/` + projectName + `/realm/` + realm,
				{
				  method: 'DELETE',
				  headers: {"Content-type": "application/json"}	
				}
			).then(response => response.json())
			.then(data => {
				$('#apprealm').prop('disabled', false);
				$('#realms').prop('disabled', false);
				$('#unsetRealmBtn').addClass('hide');
				$('#linkRealmBtn').removeClass('hide');
				toastr.success(messagesForms.operations.genOpSuccess,'');
				wizardStepReset();
				selectedRealm = '';
			}).catch(error => {
				toastr.error(messagesForms.operations.genOpError,error.message);
	        });
		} else {
			toastr.info(projectCreateJson.validations.selectRealm,'');
		}
	}
	
	//control checkbox para crear un nuevo realm en vez de asociar uno existente
	function checkCreateRealmApp(){
		if($('#apprealm').is(':checked')){
			$('#createRealmAppModel').removeClass('hide');
			$('#select-realm').addClass('hide');
		}else{
			$('#createRealmAppModel').addClass('hide');
			$('#select-realm').removeClass('hide');
		}
		manageWizardStep();
	}
	
	//control checkbox para crear un nuevo proyecto web
	function checkCreateWebProject(){
		
		if($('#newwebproject').is(':checked')){
			$('#webproject-create-model').removeClass('hide');
		}else{
			$('#webproject-create-model').addClass('hide');
		}
		manageWizardStep();
	}
		
	//función que crea un realm 
	//además se trae los roles del realm para rellenar el selectpicker 
	function checkCreateRealmUsersApp(){
		if($('#apprealmsuserass').is(':checked')){
			createRealm();
		}else{
			$('#addUsersRealmModel').addClass('hide');
		}
		manageWizardStep();
	}
	
	function createRealm(){
		var csrf_value = $("meta[name='_csrf']").attr("content");
		var csrf_header = $("meta[name='_csrf_header']").attr("content"); 
		$('#pulse').attr('class', 'col-md-12');
		toastr.info(projectCreateJson.validations.messageInfoCreate);
		$('#continueBtn').prop('disabled', true);
		
		let identification = $('#realmname').val();
		let description = $('#realm-description').val();
		var listRoles = [];
		$("#datamodel_properties tbody tr").each(function(tr) {
			listRoles.push({
				name : this.dataset.rolename,
				description : this.dataset.roledescription
			});
		});
		
		let _realmBody = {
			"identification": identification,
			"description": description,
			"realmId": identification,
			"name": identification,
			"roles": listRoles
		}
		let realmName = identification;
		let projectName = $('#projectname').val();
	 
		//Crear realm para hacer la asociación de usuarios-roles
		fetch(`/controlpanel/api/realms/`,
			{
			  method: 'POST',
			  body: JSON.stringify(_realmBody),
			  headers: {"Content-type": "application/json",
				  			[csrf_header]: csrf_value}
			})
			.then(response => {
				var res;
				try {
					JSON.parse(response);
					res = response.json();
				} catch(e){
					res =  response.text();
				}
				return res;
			})
			.then(data => {
				if(data != ""){
					$('#pulse').attr('class', 'col-md-12 hide');
					throw new Error(data);
					
				}
				
				fetch(`/controlpanel/api/projects/wizard/` + projectName + `/realm/` + realmName, 
				{
					method: 'POST',
					 headers: {"Content-type": "application/json",
				  			[csrf_header]: csrf_value}
				}).then(response => response.json()
				).then(data => {
					selectedRealm = realmName;
					realmCreated(listRoles);
					$('#pulse').attr('class', 'col-md-12 hide');
						toastr.success(projectCreateJson.validations.messageSuccessCreate);
					if(!$('#apprealmsuserass').is(':checked')){
						//setResourcesTable();
						setCreateResourcesModal();
						$('#apprealmsuserass').prop('disabled', true);
-       				$('#button2').prop('disabled', true);
					}
				}).catch(error => {
					$('#pulse').attr('class', 'col-md-12 hide');
					toastr.error(messagesForms.operations.genOpError,error.message);
					$('#apprealmsuserass').prop( "checked", false );
		        });
			}).catch(error => {
				$('#pulse').attr('class', 'col-md-12 hide');
				toastr.error(messagesForms.operations.genOpError,error.message);
				$('#apprealmsuserass').prop( "checked", false );
	       	});
	}
	
	function realmCreated(listRoles){
		$("#realmname").prop('disabled', true);
		$("#realm-description").prop('disabled', true);
		$("#roleDescription").prop('disabled', true);
		$("#roleName").prop('disabled', true);
		$("#apprealm").prop('disabled', true);
		$("#datamodel_properties").find("input,button,textarea,select").attr("disabled", "disabled");
		if($('#apprealmsuserass').is(':checked')){
			$("#button2").prop('disabled', true);
			$('#addUsersRealmModel').removeClass('hide');
		}
		
		for(var idx in listRoles){
			$('#roles').append('<option value=' + listRoles[idx].name + '>' + listRoles[idx].name + '</option>');
		}
		$('#roles').selectpicker('refresh');
		
	}
	
	//función que añade el nuevo rol a la tabla
	function addRoleRow() {

		var roleName = $("#roleName").val();
		var roleDescription = $("#roleDescription").val();
		var error = false;

		$("#datamodel_properties tbody tr").each(function(tr) {
			if (roleName === this.dataset.rolename){
				toastr.error(messagesForms.operations.genOpError,projectCreateJson.validations.existingRole);
				error = true;
				return false;
			}
		});

		if (error){
			return false;
		}

		if (roleName === "" || roleName.length < 2) {
			toastr.error(messagesForms.operations.genOpError,projectCreateJson.fieldEmpty);
			return false;
		}
		if(roleName.length > 24) {
			toastr.error(messagesForms.operations.genOpError,projectCreateJson.longField);
			return false;
		}
		if (roleDescription === "" || roleDescription.length < 5) {
			toastr.error(messagesForms.operations.genOpError,projectCreateJson.fieldEmpty);
			return false;
		}
		$('#datamodel_properties > tbody')
				.append(
						'<tr data-roleName="'
								+ roleName
								+ '" data-roleDescription="'
								+ roleDescription
								+ '" ><td>'
								+ roleName
								+ '</td><td >'
								+ roleDescription
								+ '</td><td><button type="button" data-property="" class="btn btn-xs btn-no-border icon-on-table color-red tooltips" style="background-color:transparent;" onclick="ProjectCreateWizardController.removeRole(this)"><i class="icon-delete"></i></button></td></tr>');
		$("#roleName").val('');
		$("#roleDescription").val('');
		manageWizardStep();
		toastr.success(messagesForms.operations.genOpSuccess,'');
	}
	
	//función que elimina un rol de la tabla
	var removeRole = function(row) {
		row.parentElement.parentElement.remove();
		manageWizardStep();
		toastr.success(messagesForms.operations.genOpSuccess,'');
	}

	//Función para controlar si el botón Continuar debe estar bloqueado o no
	var manageWizardStep = function(){
		if (wizardStepValid()){
			wizardStepForward();
		} else {
			wizardStepReset();
		}
	}
	
	//validación para bloquear o desbloquear el botón Continuar del wizard
	var wizardStepValid = function(){
		if (wizardStep == 1){
			if($('#projectname').val().length >= 5 && $('#projectdescription').val().length >= 5){
				return true;
			} else {
				return false;
			}
		} else if (wizardStep == 2){
			if($('#apprealm').is(':checked') && !($('#apprealmsuserass').is(':checked'))){
				if($('#realmname').val().length>=5 && $('#realm-description').val().length >=5 && document.getElementById("datamodel_properties").rows.length > 1){
					$('#apprealmsuserass').prop('disabled', false);
					return true;
				}
			} else if($('#apprealm').is(':checked') && $('#apprealmsuserass').is(':checked')){
				if(document.getElementById("app_autthorizations").rows.length <= 1){
					return false;
				} else {
					return (document.getElementsByName("users[]")[0].value != '');
				}
			} else{
				return false;
			}
		} else if(wizardStep == 4){
			if($('#newwebproject').is(':checked')){
				if($('#gitlab-site').val().length >= 5 && $('#gitlab-user').val().length >= 3 &&
				$('#gitlab-private-token').val().length >= 5 && $('#gitlab-project').val().length >= 5 &&
				$('#gitlab-branch').val().length >= 2){
					/* //Comprobar los campos de traducción por elemento (forms y dashboards)
					$('#forms-list tbody tr').each(function(tr) {
						var idResourceTable = $(this).closest('tr').find('input[name=\'identifications[]\']').val();
						$("#setlanguage-modal-FORM-"+idResourceTable+" .setlanguage-body div input").each(function() {
							if($(this).val().length == 0){
								return false;
							}
						});
					});
					$('#dashboards-list tbody tr').each(function(tr) {
						var idResourceTable = $(this).closest('tr').find('input[name=\'identifications[]\']').val();
						$("#setlanguage-modal-DASHBOARD-"+idResourceTable+" .setlanguage-body div input").each(function() {
							if($(this).val().length == 0){
								return false;
							}
						});
					});*/
					return true;
				} else {return false;}
			} else {return true;}
		} else {return true;}
	}
	
	//Función que pone el botón Continuar habilitado
	var wizardStepForward = function(){
		$('#continueBtn').prop('disabled', false);
		if (wizardStep == 1){
			$('#stepOneCheckbox').prop('checked', true);
			$('#stepOneCheckbox').prop('disabled', false);
			$('#stepOneCheckbox').nextAll('span:first').addClass('wizard-success-step');
		} else if (wizardStep == 2){
			$('#stepTwoCheckbox').prop('checked', true);
			$('#stepTwoCheckbox').prop('disabled', false);
			$('#stepTwoCheckbox').nextAll('span:first').addClass('wizard-success-step');
		} else if (wizardStep == 3){
			$('#stepThreeCheckbox').prop('checked', true);
			$('#stepThreeCheckbox').prop('disabled', false);
			$('#stepThreeCheckbox').nextAll('span:first').addClass('wizard-success-step');
		} else if (wizardStep == 4){
			$('#stepFourCheckbox').prop('checked', true);
			$('#stepFourCheckbox').prop('disabled', false);
			$('#stepFourCheckbox').nextAll('span:first').addClass('wizard-success-step');
		}
	}
	
	//función que pone el botón continuar bloqueado
	var wizardStepReset = function(){
		$('#continueBtn').prop('disabled', true);
		if (wizardStep == 1){
			$('#stepOneCheckbox').prop('checked', false);
			$('#stepOneCheckbox').prop('disabled', true);
			$('#stepOneCheckbox').nextAll('span:first').removeClass('wizard-success-step');
		} else if (wizardStep == 2){
			$('#stepTwoCheckbox').prop('checked', false);
			$('#stepTwoCheckbox').prop('disabled', true);
			$('#stepTwoCheckbox').nextAll('span:first').removeClass('wizard-success-step');
		} else if (wizardStep == 3){
			$('#stepThreeCheckbox').prop('checked', false);
			$('#stepThreeCheckbox').prop('disabled', true);
			$('#stepThreeCheckbox').nextAll('span:first').removeClass('wizard-success-step');
		} else if (wizardStep == 4){
			$('#stepFourCheckbox').prop('checked', false);
			$('#stepFourCheckbox').prop('disabled', true);
			$('#stepFourCheckbox').nextAll('span:first').removeClass('wizard-success-step');
		}
	}
	
	//función que define qué se hace al pulsar continuar en cada pantalla
	var wizardStepContinue = function(){
		if (wizardStep == 1){
			createApp();
		} else if (wizardStep == 2){
			//Si no se ha creado el realm, crearlo y rellenar tabla de recursos
			if($('#apprealm').is(':checked') && !$('#apprealmsuserass').is(':checked')){
				if(selectedRealm == ""){
					selectedRealm = $('#realmname').val();
					createRealm();
				} else {setCreateResourcesModal();}
			} else if($('#apprealmsuserass').is(':checked')){
				setCreateResourcesModal();
			} else {
				//Si se ha seleccionado un realm existente, rellenar tabla con los recursos para el usuario
				selectedRealm = $('#realms').val();
				setCreateResourcesModal();
			}
			$('#apprealmsuserass').prop('disabled', true);
			$('#button2').prop('disabled', true);
			
		}else if(wizardStep == 3){
			fetch(`/controlpanel/api/projects/` + projectNameVar + `/resources`,
				{
				  method: 'GET',
				  headers: {"Content-type": "application/json"}	
				}
			).then(response => response.json())
			.then(data => {
				//let dataGroupByResource = groupBy(data, 'resource', 'resourceType');
				 var helper = {};
				 var firstTime = true;
				 var dataGroupByTypeAndResource = data.reduce(function(r, o) {
					 if(firstTime){
						 r = [];
						 firstTime = false;
					 }
				 	var key = o.resourceType + '-' + o.resource;
					if(!helper[key]) {
						helper[key] = Object.assign({}, o); // create a copy of o
					    r.push(helper[key]);
					} else {
						helper[key].id += ("," + o.id);
					    helper[key].role += ("," + o.role);
					}
					return r;
				  }, {});
				$.each(dataGroupByTypeAndResource, function(key, value){
					if(value.resourceType =="FORM"){
						addLanguageModal(value.resource, value.resourceType);
						var formBodyHtml =
							'<tr>' + 
								'<td>' +
									'<input type="text" size="30" name="identifications[]" readonly="readonly" class="margin-top-4 no-border" value="'+value.resource+'"/>'+
								'</td>'+
								'<td>'+
									'<input class="margin-top-4 no-border" type="number" min="1" name="position[]" value="1" step="1"/>' +
								'</td>'+
								'<td>'+
									'<select class="form-control select-modal menuicon" data-show-content="true" id="'+ value.resource + value.resourceType+'"></select>' +
								'</td>'+
								'<td>'+
									'<button style="display: block;margin: auto;" type="button" class="btn btn-outline blue" th:value="#{project.wizard.language}" onclick="$(\'#setlanguage-modal-'+ value.resourceType + '-' + value.resource + '\').modal(\'show\');" ><i class="fa fa-language"></i></button>'+	
								'</td>'+
								'<td>'+
									'<select name="authorizing[]" class="form-control selectpicker authorizing" multiple="multiple" data-selected-text-format="count > 2" data-size="5" data-live-search="true" data-width="100%">';
                                  	const roles = value.role.split(',');
									for(var i = 0; i<roles.length; i++){	
										formBodyHtml += '<option value="'+roles[i]+'" text="'+roles[i]+'" >'+roles[i]+'</option>';
									};																						
						formBodyHtml +=	'</select>'+
								'</td>'+
							'</tr>';
						$("#forms-list > tbody").append(formBodyHtml);
						addMenuIcons(value.resource + value.resourceType);
					} else if(value.resourceType == "DASHBOARD"){
						addLanguageModal(value.resource, value.resourceType);
						var dashBodyHtml =
							'<tr>' + 
								'<td>' +
									'<input type="text" size="30" name="identifications[]" readonly="readonly" class="margin-top-4 no-border" value="'+value.resource+'"/>'+
								'</td>'+
								'<td>'+
									'<input class="margin-top-4 no-border" type="number" min="1" name="position[]" value="1" step="1"/>' +
								'</td>'+
								'<td>'+
									'<select class="form-control select-modal menuicon" data-show-content="true" id="'+ value.resource + value.resourceType+'"></select>' +
								'</td>'+
								'<td>'+
									'<button style="display: block;margin: auto;" type="button" class="btn btn-outline blue" th:value="#{project.wizard.language}" onclick="$(\'#setlanguage-modal-'+ value.resourceType + '-' + value.resource + '\').modal(\'show\');" ><i class="fa fa-language"></i></button>'+							
								'</td>'+
								'<td>'+
									'<select name="authorizing[]" class="form-control selectpicker authorizing" multiple="multiple" data-selected-text-format="count > 2" data-size="5" data-live-search="true" data-width="100%">';
                                    const roles = value.role.split(',');
									for(var i = 0; i<roles.length; i++){	
										dashBodyHtml += '<option value="'+roles[i]+'" text="'+roles[i]+'" >'+roles[i]+'</option>';
									};																																
						dashBodyHtml +=	'</select>'+
								'</td>'+
							'</tr>';
						$("#dashboards-list > tbody").append(dashBodyHtml);
						addMenuIcons(value.resource + value.resourceType);
					}
				});
				 $('.selectpicker').selectpicker({iconBase: 'fa', tickIcon: 'fa-check'});
			});
			
			$('#tab-webproject a').removeClass('disabled');
			$('#tab-webproject a').click();
			manageWizardStep();
			wizardStep = 4;
			manageWizardStep();
		} else if(wizardStep == 4){
			$('#tab-confirmation a').removeClass('disabled');
			$('#tab-confirmation a').click();
			
			$('#continueBtn').addClass('hide');
			$('#createWizardBtn').removeClass('hide');
			
			$('#stepFiveCheckbox').prop('checked', true);
			$('#stepFiveCheckbox').prop('disabled', false);
			$('#stepFiveCheckbox').nextAll('span:first').addClass('wizard-success-step');
		}
	}
	
	function setCreateResourcesModal(){
		var userRole = projectCreateJson.userRole;
		fetch(`/controlpanel/api/projects/resourcesTypes`,
			{
			  method: 'GET'
			}
		).then(response => {
			return response.text();
		})
		.then(data => {
			var array = JSON.parse(data);
			var html ="";
			array = array.filter(data => data != "VIRTUALBUCKET");
			array.forEach((value) =>  {
				var type = value.toUpperCase();
				var navigateUrl;
				if(type == "ONTOLOGY"){
					navigateUrl="javascript:navigateUrl('/controlpanel/ontologies/create');"
				} else if(type == "ONTOLOGYVIRTUALDATASOURCE"){
					navigateUrl="javascript:navigateUrl('/controlpanel/virtualdatasources/create');";
				} else if(type == "API"){
					navigateUrl = "javascript:navigateUrl('/controlpanel/apimanager/create');";
				} else if(type == "BINARYFILE"){
					navigateUrl="javascript:navigateUrl('/controlpanel/files/list/true');";
				}else if(type == "CLIENTPLATFORM"){
					navigateUrl="javascript:navigateUrl('/controlpanel/devices/create');";
				}else if(type == "CONFIGURATION"){
					navigateUrl="javascript:navigateUrl('/controlpanel/configurations/create');";
				}else if(type == "DASHBOARD"){
					navigateUrl="javascript:navigateUrl('/controlpanel/dashboards/create');";
				}else if(type == "DIGITALTWIN"){
					navigateUrl="javascript:navigateUrl('/controlpanel/digitaltwins/create');";
				}else if(type == "DIGITALTWINTEMPLATE"){
					navigateUrl="javascript:navigateUrl('/controlpanel/digitaltwintemplates/create');";
				}else if(type == "FLOWDOMAIN"){
					navigateUrl="javascript:navigateUrl('/controlpanel/flows/create');";
				}else if(type == "FORM"){
					navigateUrl="javascript:navigateUrl('/controlpanel/forms/create');";
				}else if(type == "GADGET"){
					navigateUrl="javascript:navigateUrl('/controlpanel/gadgets/create');";
				}else if(type == "GADGETDATASOURCE"){
					navigateUrl="javascript:navigateUrl('/controlpanel/datasources/create');";
				}else if(type == "GADGETTEMPLATE"){
					navigateUrl="javascript:navigateUrl('/controlpanel/gadgettemplates/create');";
				}else if(type == "MICROSERVICE"){
					navigateUrl="javascript:navigateUrl('/controlpanel/microservices/create');";
				}else if(type == "REPORT"){
					navigateUrl="javascript:navigateUrl('/controlpanel/reports/create');";
				}else if(type == "NOTEBOOK"){
					navigateUrl="javascript:navigateUrl('/controlpanel/notebooks/list/true');";
				}else if(type == "DATAFLOW"){
					navigateUrl="javascript:navigateUrl('/controlpanel/dataflow/list/true');";
				}else if(type == "BPMDIAGRAM"){
					navigateUrl="javascript:navigateUrl('/controlpanel/bpm/bpm-diagram/create');";
				}else if(type == "MAILBOX"){
					navigateUrl="javascript:navigateUrl('/controlpanel/mailbox/create');";
				}
				
				if ((userRole == "ROLE_DEVELOPER" && type != "NOTEBOOK" && type != "DATAFLOW") || userRole == "ROLE_DATASCIENTIST") {
    				html += '<div id="div_' + type + '" class="row main margin-left-40 margin-bottom-10">' +
		            '<span>' + projectCreateJson.typeName[type].toUpperCase()  + '</span>' +
		            '<button type="button" class="btn btn-primary button-plus-create pull-right margin-right-40" title="Create Resource" onclick="' + navigateUrl + '"><a><i class="icon-new" style="color:white;"></i></a></button>' +
		            '</div>';
				}
			});
			$("#resources-creates").append(html);
			$('#tab-resources a').removeClass('disabled');
			$('#tab-resources a').click();
			wizardStep = 3;
			$('#apprealm').prop('disabled', true);
			$('#realms').prop('disabled', true);
			$('#linkRealmBtn').prop('disabled', true);
			$('#unsetRealmBtn').prop('disabled', true);
		});
	}
	
	function setResourcesTable(){
		fetch(`/controlpanel/api/realms/` + selectedRealm + `/roles`,
			{
			  method: 'GET',
			  headers: {"Content-type": "application/json"}
			}
		).then(response => {
			if(response.status == 200){
				return response.json();
			} else {
				return  response.text();
			}
		})
		.then(data => {
			if(!Array.isArray(data)){
				throw new Error(data);
			}
			var htmlListRoles;
			if(data.length > 0){
				htmlListRoles = '<option th:value="#{project.users.all}" th:text="#{project.users.all}">ALL</option>';
				$.each(data, function(key, value){
					htmlListRoles = htmlListRoles + '<option value="'+value.name+'" text="'+value.name+'" >'+value.name+'</option>';
				});
			}
				
			fetch(`/controlpanel/api/projects/wizard/resources`,
			{
			  method: 'GET',
			  headers: {"Content-type": "application/json"}
			}
			).then(response => response.json())
			.then(data => {
				$("#resources-results-body").empty();
				$.each(data, function(key, value){
					value.type = value.type.toUpperCase();
					if(value.type == "ONTOLOGY"){
						value.type = "ENTITY";
					}
					if(value.type == "FORM"){
						value.type = "FORM ";
					}
					if(value.type == "GADGET"){
						value.type = "GADGET ";
					}
					$("#resources-results-wizard > tbody").append(
						'<tr>' + 
							'<td>' +
								'<input type="text" name="identifications[]" readonly="readonly" data-id="'+value.id+'" class="margin-top-4 no-border" value="'+value.identification+'"/>'+
							'</td>'+
							'<td>'+
								'<input type="text" name="types[]" readonly="readonly" class="margin-top-4 no-border" value="'+value.type+'"/>'+
							'</td>'+
							'<td>'+
								'<select name="accesstypes[]" class="form-control select-modal accesstypes" data-live-search="true" data-width="100%" >	'+		
									'<option value="" th:text="#{project.resource.selectaccess}"> Select Access Type...</option>'+
									'<option value="VIEW" text="VIEW"> VIEW </option>'+
									'<option value="MANAGE" text="MANAGE"> MANAGE </option>'+
								'</select>'+
							'</td>'+
							'<td>'+
								'<select name="authorizing[]" class="form-control select-modal authorizing" data-live-search="true" data-width="100%" >'+	
									'<option value="" th:text="#{app.roleselect}"> Select Role...</option>'+
									htmlListRoles +												
								'</select>'+
							'</td>'+
							'<td>'+
								'<button type="button" class="btn btn-sm btn-circle btn-outline blue" onclick="ProjectCreateWizardController.insertAuthorization(this)" th:text="#{app.insertauthorization}">Insert Assignment</button>'+
							'</td>'+
						'</tr>'
					);
				});
				document.getElementById('resources-create-modal-wizard').style.display = null;
				$('#resources-modal-wizard').modal('show');
			}).catch(error => {
					toastr.error(messagesForms.operations.genOpError,error.message);
		        });
		}).catch(error => {
			toastr.error(messagesForms.operations.genOpError,error.message);
		});
	}

	function filterResources(){
		const trs = document.querySelectorAll('#resources-results-wizard tr:not(.header)');
		//const filter = document.querySelector('#filterResources').value;
		const typeFilter = document.querySelector('#filterType').value;
		//const regex = new RegExp('(?=.*'+filter+')(?=.*'+typeFilter+')', 'gi');
		const regex = new RegExp(typeFilter, 'gi');
		const isFoundInTds = td => regex.test(td.innerHTML);
		const isFound = childrenArr => childrenArr.some(isFoundInTds);
		const setTrStyleDisplay = ({ style, children }) => {
		  style.display = isFound([
		    ...children // <-- All columns
		  ]) ? '' : 'none' 
		}
		trs.forEach(setTrStyleDisplay);
		
	
	}


	function addLanguageModal(resource, resourceType){
		var html = $('#setlanguage-modal').html();
		const modal = document.createElement('div');
		modal.classList.add('modal');
		modal.classList.add('language-modal');
		modal.classList.add('fade');
		modal.id = 'setlanguage-modal-'+ resourceType + '-' + resource;
		modal.hidden = true;
		modal.innerHTML = html;
		document.body.appendChild(modal);
	}
	
	function addMenuIcons(selectId){
		const select = document.getElementById(selectId);
	  	for (const iconName in iconData) {
	   		const option = document.createElement('option');
	    	option.value = iconName;
	
		    const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
		    svg.setAttribute('viewBox', '0 0 16 16');
		    svg.setAttribute('style', 'width:10px');
		    svg.innerHTML = `<path d="${iconData[iconName][0]}"></path>`;
		
		    const svgContent = svg.outerHTML;
		    const optionContent = `<i>${svgContent}</i> ${iconName}`;
		
		    option.textContent = iconName;
		    option.setAttribute('data-content', optionContent);
		
		    select.appendChild(option);
		  }
	
	  	$('#'+selectId+'').selectpicker();
	}
	
	//Función para crear la aplicación
	function createApp(){
		let identification = $('#projectname').val();
		let description = $('#projectdescription').val();
		projectNameVar = identification;
		let _appBody = {
			"identification": identification,
			"description": description,
			"type": "ENGINE"
		}
		fetch(`/controlpanel/api/projects/?viaWizard=true`,
			{
			  method: 'POST',
			  body: JSON.stringify(_appBody),
			  headers: {"Content-type": "application/json"}	
			}
		).then(response => {
			var res;
			try {
				JSON.parse(response);
				res = response.json();
			} catch(e){
				res =  response.text();
			}
			return res;
		})
		.then(data => {
			if(data == "OK"){
				createRealmsSelectPicker();
			} else {
				throw new Error(data);
			}
		}).catch(error => {
			toastr.error(messagesForms.operations.genOpError,error.message);
        });
	}
	
	function createRealmsSelectPicker(){
		fetch(`/controlpanel/api/realms/notAssociationByProjectId`,
		{
		  method: 'GET',
		  headers: {"Content-type": "application/json"}	
		}
		).then(response => response.json())
		.then(data => {
			$.each(data, function(key, value){
				$("#realms").append('<option value="'+ value.identification +'">'+value.identification+'</option>');
			});
			$("#realms").selectpicker("refresh");
			$('#tab-realms a').removeClass('disabled');
			$('#tab-realms a').click();
			$('#continueBtn').prop('disabled', true);
			$('#projectname').prop('disabled', true);
			$('#projectdescription').prop('disabled', true);
			wizardStep = 2;
			manageWizardStep();
		}).catch(error => {
			toastr.error(messagesForms.operations.genOpError,error.message);
        });		
	}
	
	// return position to find authId.
	var foundIndexAuth = function(what,item,what2,item2,arr){
		var found = '';
		arr.forEach(function(element, index, array) {
			if ( what === element[item] && what2 === element[item2]){ found = index;  console.log("a[" + index + "] = " + element[item] + ' Founded in position: ' + found ); } 		
		});		
		return found;
	}
	
	//Función para insertar una autorización de un recurso
	var insertAuthorization = function(obj) {
		var id = null;
		var type = $(obj).closest('tr').find('input[name=\'types[]\']').val().toUpperCase();
		var resource = $(obj).closest('tr').find('input[name=\'identifications[]\']').val();
		var accesstype = $(obj).closest('tr').find(
				'select.accesstypes :selected').val();
		var authorizing = $(obj).closest('tr').find(
				'select.authorizing :selected').val();

		if (accesstype == '' || authorizing == '') {
			toastr.info(projectCreateJson.validations.selectAccessAndUser,'');
		} else {
			if(type == "ENTITY"){
				type = "ONTOLOGY";
			} else if(type == "EXTERNAL DATABASE CONNECTION"){
				type = "ONTOLOGYVIRTUALDATASOURCE";
			}
			if(type == "BINARYFILE"){
				 id = $(obj).closest('tr').find('input').data('id');
			}
			var authorization;
			if(type == "API"){
				var apiresource = resource.split(" ")[0];
				var version = resource.split(" ")[2].split("V")[1];
				authorization = [{
					'resource' : apiresource,
					'role' : authorizing,
					'accessType' : accesstype,
					'resourceType': type,
					'realm': selectedRealm,
					'version': version
				}];
			} else {
				authorization = [{
					'resource' : resource,
					'role' : authorizing,
					'accessType' : accesstype,
					'resourceType': type,
					'realm': selectedRealm,
					'id': id
				}];
			}
			
			fetch(`/controlpanel/api/projects/` + projectNameVar + `/resources/realm/`,{
				  method: 'POST',
				  body: JSON.stringify(authorization),
				  headers: {"Content-type": "application/json"}	
			})
			.then(response => response.json())
	        .then(data => {
				$.each(data, function(key, value){
					if(value != "OK"){
						toastr.error(messagesForms.operations.genOpError,value);
					} else {
						fetch(`/controlpanel/api/projects/wizard/` + projectNameVar + `/authorizations/`,{
							  method: 'GET',
							  headers: {"Content-type": "application/json"}	
						})
						.then(response => response.json())
						.then(data => {
							$("#resource-access-list-wizard > tbody").empty();
							createResourcesAssignedTable(data);
							toastr.success(messagesForms.operations.genOpSuccess,"");
						});
						
					}
				});
			}).catch(error => {
			toastr.error(messagesForms.operations.genOpError,error.message);
        });
			
		}
	}
	
	var createResourcesAssignedTable = function(authorization){
		authorization.forEach((assignedResource) => {
			console.log(authorization)
			var type = assignedResource.resourceType;
			var resource = assignedResource.resource;
			var accesstype = assignedResource.accessType;
			var authorizing = assignedResource.role;
			var typeClass;
			var id = assignedResource.id;
			if(type == "FORM"){
				typeClass= 'class="fa la-wpforms font-lg"';
			} else if(type == "ONTOLOGY" || type == "ENTITY"){
				type = "ENTITY";
				typeClass= 'class="fa flaticon-network font-lg"';
			}else if(type == "API"){
				var version = assignedResource.version;
				resource = resource.concat(" - V" + version);
				typeClass= 'class="fa flaticon-multimedia font-lg"';
			}else if(type == "DIGITALTWINDEVICE"){
				typeClass= 'class="fa flaticon-medical font-lg"';
			}else if(type == "CLIENTPLATFORM"){
				typeClass= 'class="fa flaticon-truck font-lg"';
			}else if(type == "NOTEBOOK"){
				typeClass= 'class="fa flaticon-interface-5 font-lg"';
			}else if(type == "FLOWDOMAIN"){
				typeClass= 'class="fa flaticon-analytics font-lg"';
			}else if(type == "GADGET"){
				typeClass= 'class="fa flaticon-app font-lg"';
			}else if(type == "DASHBOARD"){
				typeClass= 'class="fa flaticon-graph font-lg"';
			}else if(type == "PIPELINE"){
				typeClass= 'class="fa flaticon-technology font-lg"';
			}else if(type == "GADGETDATASOURCE"){
				typeClass= 'class="la la-database font-lg"';
			}else if(type == "ONTOLOGYVIRTUALDATASOURCE" || type == "EXTERNAL DATABASE CONNECTION"){
				type = "EXTERNAL DATABASE CONNECTION";
				typeClass= 'class="la la-database font-lg"';
			}else if(type == "CONFIGURATION"){
				typeClass= 'class="fa flaticon-technology font-lg"';
			}else if(type == "REPORT"){
				typeClass= 'class="la la-folder-open font-lg"';
			}else if(type == "BINARYFILE"){
				typeClass= 'class="la la-file font-lg"';
			}else if(type == "GADGETTEMPLATE"){
				typeClass= 'class="fa flaticon-app font-lg"';
			}
			
			$("#resource-access-list-wizard > tbody").append(
				'<tr class="table-model resource-row">' +	
					'<td>'+
						'<i '+ typeClass +'></i>'+
						'<input type="text" name="typesadded[]" readonly="readonly" class="margin-top-4 no-border" value='+ type+' text='+ type+' />'+
					'</td>'+
					'<td>'+
						'<input type="text" name="identificationsadded[]" readonly="readonly" class="margin-top-4 no-border" style="width: -webkit-fill-available;" data-ident="'+id+'"  value="'+resource+'" title="'+resource+'" text="'+resource+'"/>'+
					'</td>'+
					'<td>' +
						'<input name="accesstypeadded[]" readonly="readonly" type="text" class="margin-top-4 no-border" value="'+accesstype+'" title="'+accesstype+'" text="'+accesstype+'"/>'+
					'</td>'+
					'<td>'+
						'<input type="text" name="usersadded[]" readonly="readonly"  class="margin-top-4 no-border" style="width: -webkit-fill-available;" value="'+authorizing +' (\''+selectedRealm+'\')" text="'+authorizing +' (\''+selectedRealm+'\')"/>'+
					'</td>'	+									
					'<td class="no-wrap text-center">'+		
						'<button type="button" class="btn btn-xs btn-no-border icon-on-table color-red tooltips deleteResourceBtn" style="background-color:transparent;" onclick="ProjectCreateWizardController.removeAuthorization(this)" th:title="#{project.resources.tooltip}"><i class="icon-delete"></i></button>'+
					'</td>'+			
				'</tr>'
			);
			document.getElementById('resources-create-modal-wizard').style.display = null;
		});
	}
	
	var removeAuthorization = function(obj) {
		var ident = null;
		var type = $(obj).closest('tr').find('input[name=\'typesadded[]\']').val().toUpperCase();
		var resource = $(obj).closest('tr').find('input[name=\'identificationsadded[]\']').val();
		var accesstype = $(obj).closest('tr').find('input[name=\'accesstypeadded[]\']').val();
		var authorizing = $(obj).closest('tr').find('input[name=\'usersadded[]\']').val();
		var role = authorizing.split(" ")[0];
		var authorization;
		if(type == "EXTERNAL"){
			type = "ONTOLOGYVIRTUALDATASOURCE";
		} else if(type == "ENTITY"){
			type = "ONTOLOGY";
		}
		if(type == "BINARYFILE"){
			 ident = $(obj).closest('tr').find('input[name=\'identificationsadded[]\']').data('ident');
		}
			if(type == "API"){
				var apiresource = resource.split(" ")[0];
				var version = resource.split(" ")[2].split("V")[1];
				authorization = [{
					'resource' : apiresource,
					'role' : role,
					'accessType' : accesstype,
					'resourceType': type,
					'realm': selectedRealm,
					'version': version
				}];
			} else {
				authorization = [{
					'resource' : resource,
					'role' : role,
					'accessType' : accesstype,
					'resourceType': type,
					'realm': selectedRealm,
					'id': ident
				}];
			}
		fetch(`/controlpanel/api/projects/` + projectNameVar + `/resources/realm`,{
		  method: 'DELETE',
		  body: JSON.stringify(authorization),
		  headers: {"Content-type": "application/json"}	
		}).then(response => response.json())
        .then(data => {
			obj.parentElement.parentElement.remove();
		}).catch(error => {
			toastr.error(messagesForms.operations.genOpError,error.message);
        });
	}	
	
	// Elimina un usuario creado asociado al realm
	function removeAuthorizationUserRealm(obj){
		logControl ? console.log(LIB_TITLE + ': removeAuthorizationUserRealm()') : '';
		let appId = $('#realmname').val();
		// AJAX REMOVE (ACTION,APPID,USER,ROLE) returns object with data.
		var selUser = $(obj).closest('tr').find("input[name='users\\[\\]']").val();
		var selRole = $(obj).closest('tr').find("input[name='rolesName\\[\\]']").val();				
		
		var removeIndex = foundIndexAuth(selUser,'users',selRole,'rolesName',authorizationsArr);				
		var selAuthorizationId = authorizationsIds[removeIndex][selUser];
		
		console.log('removeAuthorizationUserRealm:' + selAuthorizationId);
		
		authorization('delete', appId, selUser, selRole, selAuthorizationId, obj );				
		manageWizardStep();
	}
	
	//Inserta un usuario autorizado con un rol en el realm 
	function insertAuthorizationUserRealm(){
		logControl ? console.log(LIB_TITLE + ': insertAuthorizationUserRealm()') : '';
		var found = false;	
		// UPDATE MODE ONLY AND VALUES on user and role
		if (($('#users').val() !== '') && ($('#roles').val() !== '')){
			let appId = $('#realmname').val();
			
			$.each(authorizationsArr, function(i, auth){
				if(auth.users == $('#users').val() && auth.rolesName == $('#roles option:selected').text())
					found=true;
			});

			if (found){
				$.alert({title: 'ERROR!', theme: 'light', content: projectCreateJson.validations.authUserRole});
			}
			else{
				// AJAX INSERT (ACTION,APPID,USER,ROLE) returns object with data.
				
				authorization('insert',appId,$('#users').val(),$('#roles').val(),'');
			}
		} else {
			toastr.error(messagesForms.operations.genOpError,projectCreateJson.validations.authuser);
		}
	}
	
	//Inserta la autorización del usuario en el realm
	var authorization = function(action,appId,userId,roleId,authorization,btn){		
		logControl ? console.log('|---> authorization()') : '';	
		var insertURL = '/controlpanel/apps/authorization';
		var deleteURL = '/controlpanel/apps/authorization/delete';
		
		var csrf_value = $("meta[name='_csrf']").attr("content");
		var csrf_header = $("meta[name='_csrf_header']").attr("content"); 
		
		if (action === 'insert'){
			console.log('    |---> Inserting... ' + insertURL);
			let authBody = {
				"realmId": appId,
				"roleName":roleId,
				"userId": userId};
			fetch(`/controlpanel/api/realms/authorization`,
	            {
	                method: 'POST',
	                body: JSON.stringify(authBody),
	                headers: { "Content-type": "application/json" }
	            }
	        )
	        .then(response => response)
	        .then(data => {
				var propAuth = {"users":userId,"rolesName":roleId,"id": appId};
				authorizationsArr.push(propAuth);
				console.log('     |---> JSONtoTable: ' + authorizationsArr.length + ' data: ' + JSON.stringify(authorizationsArr));
					// store ids for after actions.	inside callback 				
					var user_id = userId;
					var auth_id = appId;
					var AuthId = {[user_id]:auth_id};
					authorizationsIds.push(AuthId);
					console.log('     |---> Auths: ' + authorizationsIds.length + ' data: ' + JSON.stringify(authorizationsIds));
					// TO-HTML
					if ($('#authorizations').attr('data-loaded') === 'true'){
						$('#app_autthorizations > tbody').html("");
						$('#app_autthorizations > tbody').append(mountableModel);
					}
					console.log('authorizationsArr: ' + authorizationsArr.length + ' Arr: ' + JSON.stringify(authorizationsArr));
					$('#app_autthorizations').mounTable(authorizationsArr,{
						model: '.authorization-model',
						noDebug: false							
					});
					
					// hide info , disable user and show table
					$('#alert-authorizations').toggle($('#alert-authorizations').hasClass('hide'));			
					$("#users").selectpicker('deselectAll');
					$("#users").selectpicker('refresh');
					$("#roles").selectpicker('deselectAll');
					$("#roles").selectpicker('refresh');
					$('#authorizations').removeClass('hide');
					$('#authorizations').attr('data-loaded',true);
					
					toastr.success(messagesForms.operations.genOpSuccess,'');
					manageWizardStep();			
			}).catch(error => {
				toastr.error(messagesForms.operations.genOpError,error.message);
	        });		
		}
		
		if (action  === 'delete'){
			console.log('    |---> Deleting... ' + userId + ' with authId:' + authorization );
			
			$.ajax({url:deleteURL, type:"POST", async: true, 
				headers: {
					[csrf_header]: csrf_value
			    },
				data: {"id": authorization},			 
				dataType:"json",
				success: function(response,status){									
					
					// remove object
					var removeIndex = authorizationsIds.map(function(item) { return item[userId]; }).indexOf(authorization);			
					authorizationsIds.splice(removeIndex, 1);
					authorizationsArr.splice(removeIndex, 1);
					
					console.log('AuthorizationsIDs: ' + JSON.stringify(authorizationsIds));
					// refresh interface. TO-DO: EL this este fallará					
					if ( response  ){ 
						$(btn).closest('tr').remove();
						$("#users").selectpicker('deselectAll');
						$("#users").selectpicker('refresh');
						$("#roles").selectpicker('deselectAll');
						$("#roles").selectpicker('refresh');
						if (authorizationsArr.length == 0){
							$('#alert-authorizations').toggle(!$('#alert-authorizations').is(':visible'));					
							$('#authorizations').addClass('hide');
						}
						toastr.success(messagesForms.operations.genOpSuccess,'');
						manageWizardStep();	
					} else { 
						toastr.error(messagesForms.operations.genOpError,'NO RESPONSE!');
					}
				}
			});			
		}	
	};
	
	function removeLanguage(obj){
		obj.parentElement.parentElement.remove();
		//Eliminar el idioma de las tablas de dashboards y forms
		var value = $(obj).closest('tr').find('input[name=\'value\']').val();
		var elementClass = value +"-language";
		$('div.'+elementClass+'').remove();
	}
	
	function addLanguage(){
		var value = $("#language-value").val();
		var language = $("#language-lang").val();
		$('#forms-languages > tbody').append(
			'<tr>'+
				'<td>'+
					'<input type="text" name="value" readonly="readonly" class="margin-top-4 no-border" value="'+value +'"/>'+
				'</td>'+
				'<td>'+
					'<input type="text" name="language" readonly="readonly" class="margin-top-4 no-border" value="'+ language +'"/>'+
				'</td>'+
				'<td class="no-wrap text-center">'+	
					'<button type="button" class="btn btn-xs btn-no-border icon-on-table color-red tooltips" style="background-color:transparent;" onclick="ProjectCreateWizardController.removeLanguage(this)" th:title="#{project.resources.tooltip}"><i class="icon-delete"></i></button>'+
				'</td>'+
			'</tr>'
		);
		//Añadir el idioma de las tablas de dashboards y forms 
		var elementClass = value + "-language";
		var html = '<div class="form-group '+elementClass +'">'+
    					'<label>'+value+'</label><span class="required"> *</span>'+
    					'<input id="'+value+'-input" type="text" class="form-control" required="required"/>'+
    				'</div>';
    	$(".setlanguage-body").append(html);
	}
	
	function showHideInfo(num){
		if(num ==1){
			hideInfo =! hideInfo;
			$('#info-wizard-modal-fragment').find('#info-wizard-modal-2').remove();
			$('#info-wizard-modal-fragment').find('#info-wizard-modal-3').remove();
			$('#info-wizard-modal-fragment').find('#info-wizard-modal-4').remove();
			if(hideInfo){
				$('#info-wizard-modal-1').addClass('hide');
				$('#buttonInfo').removeClass('hide');
			}else{
				$('#info-wizard-modal-1').removeClass('hide');
				$('#buttonInfo').addClass('hide');
			}
		} else if(num == 2){
			hideInfo2 =! hideInfo2;
			$('#info-wizard-modal-fragment2').find('#info-wizard-modal-1').remove();
			$('#info-wizard-modal-fragment2').find('#info-wizard-modal-3').remove();
			$('#info-wizard-modal-fragment2').find('#info-wizard-modal-4').remove();
			if(hideInfo2){
				$('#info-wizard-modal-2').addClass('hide');
				$('#buttonInfo2').removeClass('hide')
				$("#realms-tab").removeClass('col-md-8');
				$("#realms-tab").removeClass('col-sm-8');
				$("#realms-tab").removeClass('col-xs-8');
				$("#button-realm-info").removeClass('col-md-4');
				$("#button-realm-info").removeClass('col-sm-4');
				$("#button-realm-info").removeClass('col-xs-4');
			}else{
				$('#info-wizard-modal-2').removeClass('hide');
				$('#buttonInfo2').addClass('hide')
				$("#realms-tab").addClass('col-md-8');
				$("#realms-tab").addClass('col-sm-8');
				$("#realms-tab").addClass('col-xs-8');
				$("#button-realm-info").addClass('col-md-4');
				$("#button-realm-info").addClass('col-sm-4');
				$("#button-realm-info").addClass('col-xs-4');
			}
		} else if(num == 3){
			hideInfo3 =! hideInfo3;
			$('#info-wizard-modal-fragment3').find('#info-wizard-modal-1').remove();
			$('#info-wizard-modal-fragment3').find('#info-wizard-modal-2').remove();
			$('#info-wizard-modal-fragment3').find('#info-wizard-modal-4').remove();
			if(hideInfo3){
				$('#info-wizard-modal-3').addClass('hide');
				$('#buttonInfo3').removeClass('hide')
				$("#resources-tab").removeClass('col-md-8');
				$("#resources-tab").removeClass('col-sm-8');
				$("#resources-tab").removeClass('col-xs-8');
				$("#button-resources-info").removeClass('col-md-4');
				$("#button-resources-info").removeClass('col-sm-4');
				$("#button-resources-info").removeClass('col-xs-4');
			} else {
				$('#info-wizard-modal-3').removeClass('hide');
				$('#buttonInfo3').addClass('hide')
				$("#resources-tab").addClass('col-md-8');
				$("#resources-tab").addClass('col-sm-8');
				$("#resources-tab").addClass('col-xs-8');
				$("#button-resources-info").addClass('col-md-4');
				$("#button-resources-info").addClass('col-sm-4');
				$("#button-resources-info").addClass('col-xs-4');
			}
		} else if(num == 4){
			hideInfo4 =! hideInfo4;
			$('#info-wizard-modal-fragment4').find('#info-wizard-modal-1').remove();
			$('#info-wizard-modal-fragment4').find('#info-wizard-modal-2').remove();
			$('#info-wizard-modal-fragment4').find('#info-wizard-modal-3').remove();
			if(hideInfo4){
				$('#info-wizard-modal-4').addClass('hide');
				$('#buttonInfo4').removeClass('hide')
				$("#webapp-tab").removeClass('col-md-8');
				$("#webapp-tab").removeClass('col-sm-8');
				$("#webapp-tab").removeClass('col-xs-8');
				$("#button-webapp-info").removeClass('col-md-4');
				$("#button-webapp-info").removeClass('col-sm-4');
				$("#button-webapp-info").removeClass('col-xs-4');
			} else {
				$('#info-wizard-modal-4').removeClass('hide');
				$('#buttonInfo4').addClass('hide');
				$("#webapp-tab").addClass('col-md-8');
				$("#webapp-tab").addClass('col-sm-8');
				$("#webapp-tab").addClass('col-xs-8');
				$("#button-webapp-info").addClass('col-md-4');
				$("#button-webapp-info").addClass('col-sm-4');
				$("#button-webapp-info").addClass('col-xs-4');
			}
		}
		
	}
	
	function checkIfWizardBacks(){
		var application = projectCreateJson.appWizardCreated;
		if(application != null){
			projectNameVar = application.identification;
			selectedRealm = application.app.identification;
			$('#projectname').val(projectNameVar);
			$('#projectdescription').val(application.description);
			
			createResourcesAssignedTable(JSON.parse(projectCreateJson.appWizardResources));
			setCreateResourcesModal();
			
			$(".wizard-option a[href='#tab_resources']").removeClass("disabled")
			$(".wizard-option a[href='#tab_resources']").trigger("click");
			$(".wizard-option a[href='#tab_realms']").addClass("disabled");
			$(".wizard-option a[href='#tab_datos']").addClass("disabled");
			$('#stepOneCheckbox').prop('checked', true);
			$('#stepTwoCheckbox').prop('checked', true);
			$('#stepTwoCheckbox').nextAll('span:first').addClass('wizard-success-step');
			$('#stepTwoCheckbox').prop('disabled', false);
		}
		
		var resourceTypeAddedVar = projectCreateJson.resourceTypeAdded;
		if(resourceTypeAddedVar == null){
			resourceTypeAddedVar = sessionStorage.resourceTypeAdded;
			sessionStorage.removeItem("resourceTypeAdded");
		}
		
		//crear modal para que el usuario introduzca el rol y el tipo de acceso
		if (resourceTypeAddedVar!=null) {
			fetch(`/controlpanel/api/realms/` + selectedRealm + `/roles`,
			{
			  method: 'GET',
			  headers: {"Content-type": "application/json"}
			}
			).then(response => {
				if(response.status == 200){
					return response.json();
				} else {
					return  response.text();
				}
			})
			.then(data => {
				if(!Array.isArray(data)){
					throw new Error(data);
				}
				var htmlListRoles;
				if(data.length > 0){
					htmlListRoles = '<option th:value="#{project.users.all}" th:text="#{project.users.all}">ALL</option>';
					$.each(data, function(key, value){
						htmlListRoles = htmlListRoles + '<option value="'+value.name+'" text="'+value.name+'" >'+value.name+'</option>';
					});
				}
				var resourceIdentificationAddedVar = projectCreateJson.resourceIdentificationAdded;
				var resourceIdAddedVar =  projectCreateJson.resourceIdAdded; 
				if(resourceIdentificationAddedVar == null){
					resourceIdentificationAddedVar = sessionStorage.resourceIdentificationAdded;
					sessionStorage.removeItem("resourceIdentificationAdded");
				}
				if(resourceIdAddedVar == null){
					resourceIdAddedVar = sessionStorage.resourceIdAdded;
					sessionStorage.removeItem("resourceIdAdded");
				}
				
				
				$("#resources-results-wizard > tbody").append(
				'<tr>' + 
					'<td>' +
						'<input type="text" name="identifications[]" readonly="readonly" data-id="'+resourceIdAddedVar+'" class="margin-top-4 no-border" value="'+resourceIdentificationAddedVar+'"/>'+
					'</td>'+
					'<td>'+
						'<input type="text" name="types[]" readonly="readonly" class="margin-top-4 no-border" value="'+resourceTypeAddedVar+'"/>'+
					'</td>'+
					'<td>'+
						'<select name="accesstypes[]" class="form-control select-modal accesstypes" data-live-search="true" data-width="100%" >	'+		
							'<option value="" th:text="#{project.resource.selectaccess}"> Select Access Type...</option>'+
							'<option value="VIEW" text="VIEW"> VIEW </option>'+
							'<option value="MANAGE" text="MANAGE"> MANAGE </option>'+
						'</select>'+
					'</td>'+
					'<td>'+
						'<select name="authorizing[]" class="form-control select-modal authorizing" data-live-search="true" data-width="100%" >'+	
							'<option value="" th:text="#{app.roleselect}"> Select Role...</option>'+
							htmlListRoles +												
						'</select>'+
					'</td>'+
					'<td>'+
						'<button type="button" class="btn btn-sm btn-circle btn-outline blue" onclick="ProjectCreateWizardController.insertAuthorization(this)" th:text="#{app.insertauthorization}">Insert Assignment</button>'+
					'</td>'+
				'</tr>');
				$('#resources-modal-wizard').modal('show');
				$('#resources-create-modal-wizard').hide();
			});
		}
	}
	
	function createWebApp(){	
		if($('#newwebproject').is(':checked')) {
			var menuElements = [];
			$('#dashboards-list tbody tr').each(function(tr) {
				var idResourceTable = $(this).closest('tr').find('input[name=\'identifications[]\']').val();
				var dlanguagesArray = [];
				$("#setlanguage-modal-DASHBOARD-"+idResourceTable+" .setlanguage-body div input").each(function() {
					dlanguagesArray.push({
						language: $(this).attr('id').split('-')[0],
						value: $(this).val()
						});
				});
			 menuElements.push({
					type : "DASHBOARD",
					idResource : idResourceTable,
					menuPosition: $(this).closest('tr').find('input[name=\'position[]\']').val(),
					icon: $(this).closest('tr').find('select.menuicon').val(),
					languages: dlanguagesArray,
					roles: $(this).closest('tr').find('select.authorizing').val()
				});
			});
		
			
			$('#forms-list tbody tr').each(function(tr) {
				var idResourceTable = $(this).closest('tr').find('input[name=\'identifications[]\']').val();
				var dlanguagesArray = [];
				$("#setlanguage-modal-FORM-"+idResourceTable+" .setlanguage-body div input").each(function() {
					dlanguagesArray.push({
						language: $(this).attr('id').split('-')[0],
						value: $(this).val()
						});
				});
				menuElements.push({
					type : "FORM",
					idResource : idResourceTable,
					menuPosition: $(this).closest('tr').find('input[name=\'position[]\']').val(),
					icon: $(this).closest('tr').find('select.menuicon').val(),
					languages: dlanguagesArray,
					roles: $(this).closest('tr').find('select.authorizing').val()
				});
			});
			
			let _webAppBody = {
				"menuInfo": {
					"login": document.getElementById("addLogin").checked,
					"menuElements": menuElements
				},
				"gitConfig": {
					"gitUrl": $('#gitlab-site').val(),
					"gitUser": $('#gitlab-user').val(),
					"gitToken": $('#gitlab-private-token').val(),
					"gitProject": $('#gitlab-project').val(),
					"gitBranch": $('#gitlab-branch').val()
				},
				"selectedRealm": selectedRealm
			}
		
			fetch(`/controlpanel/api/projects/wizard/` + projectNameVar + `/webproject/create`, 
			{
				method: 'POST',
				body: JSON.stringify(_webAppBody),
				headers: {"Content-type": "application/json"}
			}).then(response => response.json()
			).then(data => {
				if(data.webApp != "OK"){
					throw new Error(data);
				} else {
					//Deploy web project
					fetch(`/controlpanel/api/webprojects/deploy/` + $('#gitlab-project').val() + "?path=webapp&branch=" + $('#gitlab-branch').val(),
					{
					  method: 'POST',
					  headers: {"Content-type": "application/json"}	
					}
					).then(response => response.text())
					.then(data => {
						if(data === "SUCCESS"){
							navigateUrl('/controlpanel/projects/list');
						} else {
							throw new Error(data);
						}
					}).catch(error => {
						toastr.error(messagesForms.operations.genOpError,error.message);
			        });
				}
			}).catch(error => {
				toastr.error(messagesForms.operations.genOpError,error.message);
	        });
	    } else {
			navigateUrl('/controlpanel/projects/list');
		}
	}
	function deleteApplication(returnList){
		fetch(`/controlpanel/api/projects/` + projectNameVar,
			{
			  method: 'DELETE',
			  headers: {"Content-type": "application/json"}	
			}
			).then(response => response.text())
			.then(data => {
				if(data === "OK"){
					if(returnList){
						navigateUrl('/controlpanel/projects/list');
					}
				} else {
					throw new Error(data);
				}
			}).catch(error => {
				toastr.error(messagesForms.operations.genOpError,error.message);
	        });
	}
	
	function deleteRealm(returnList){
		fetch(`/controlpanel/api/realms/` + selectedRealm,
			{
			  method: 'DELETE',
			  headers: {"Content-type": "application/json"}	
			}
			).then(response => response.text())
			.then(data => {
				if(returnList){
					navigateUrl('/controlpanel/projects/list');
				}
			}).catch(error => {
				toastr.error(messagesForms.operations.genOpError,error.message);
	        });
	}
	
	function deleteElements(){
		if(wizardStep == 1){
			navigateUrl('/controlpanel/projects/list');
		} else if(wizardStep >= 2){
			if($('#apprealm').is(':checked') && !$('#apprealmsuserass').is(':disabled')){
				deleteRealm(false);
				deleteApplication(true);
			} else {
				deleteApplication(true);
			}			
		}		
	}
	
	return {
		addWebProjectWizard : function() {
			addWebProjectWizard();
		},
		setRealm : function() {
			setRealm();
		},
		unsetRealm: function() {
			unsetRealm();
		},
		removeWebProjectWizard : function() {
			removeWebProjectWizard();
		},
		sortHTML : function(id, sel, sortvalue){
			sortHTML(id, sel, sortvalue);
		},
		addRoleRow: function(){
			addRoleRow();
		},
		wizardContinue: function(){
			wizardStepContinue();
		},
		removeRole: function(row){
			removeRole(row);
		},
		removeAuthorizationUserRealm: function(row){
			removeAuthorizationUserRealm(row);
		},
		insertAuthorizationUserRealm: function(){
			insertAuthorizationUserRealm();
		},
		insertAuthorization: function(row) {
			insertAuthorization(row);
		},
		removeAuthorization: function(id) {
			removeAuthorization(id);
		},
		removeLanguage: function(id){
			removeLanguage(id);
		},
		addLanguage: function(){
			addLanguage();
		},
		showHideInfo: function(num){
			showHideInfo(num);
		},
		setResourcesTable: function() {
			setResourcesTable();
		},
		createWebApp: function() {
			createWebApp();
		},
		deleteElements: function(){
			deleteElements();
		},
		filterResources: function(){
			filterResources();
		},
		manageWizardStep: function(){
			manageWizardStep();
		},
		init : function() {
			initTemplateElements();
			handleValidation();
			showHideInfo(1);
			showHideInfo(2);
			showHideInfo(3);
			showHideInfo(4);
			
			//Por defecto dejar checkeada la creación del realm y web project
			$('#apprealm').prop( "checked", true );
			$('#newwebproject').prop( "checked", true );
			
			$('#apprealm').on('click', function(){
				checkCreateRealmApp();				
			});
			checkCreateRealmApp();
			
			$('#apprealmsuserass').on('click', function(){
				checkCreateRealmUsersApp();			
			});
			checkCreateRealmUsersApp();
			
			$('#newwebproject').on('click', function(){
				checkCreateWebProject();				
			});
			checkCreateWebProject();
		},
		// REDIRECT
		go : function(url) {
			logControl ? console.log(LIB_TITLE + ': go()') : '';
			navigateUrl(url);
		},
		// VALIDATE IMAGE SIZE
		validateImageSize: function() {
			logControl ? console.log(LIB_TITLE + ': validateImgSize()') : '';
			validateImgSize();
		},
	}

}();

// AUTO INIT CONTROLLER WHEN READY
jQuery(document).ready(function() {

	// LOADING JSON DATA FROM THE TEMPLATE (CONST, i18, ...)
	// ProjectCreateController.load(appCreateJson);

	// AUTO INIT CONTROLLER.
	ProjectCreateWizardController.init();
});
