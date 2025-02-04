var FlowiseInstanceCreateController = function() {
	
	// DEFAULT PARAMETERS, VAR, CONSTS. 
    var APPNAME = 'onesait Platform Control Panel'; 
	var LIB_TITLE = 'Flowise Instnace Controller';	
    var logControl = 1;
	var LANGUAGE = ['es'];
	var currentLanguage = ''; // loaded from template.	
	var internalLanguage = 'en';	
	var validMetaInf = false;
	var hasId = false; // instance
	var waitingForFlowiseInstanceValidation = false;
	
	// REDIRECT URL
	var navigateUrl = function(url){
		window.location.href = url; 
	}
	
	// DELETE DASHBOARD
	var deleteFlowiseInstanceConfirmation = function(dashboardId){
		console.log('deleteFlowiseInstanceConfirmation() -> formId: '+ dashboardId);		
		// no Id no fun!
		if ( !dashboardId ) {$.alert({title: 'ERROR!',type: 'red' , theme: 'dark', content: 'NO FLOWISE INSTANCE SELECTED!'}); return false; }
		
		logControl ? console.log('deleteFlowiseInstanceConfirmation() -> formAction: ' + $('.delete_flowise_instance_form').attr('action') + ' ID: ' + $('.delete_flowise_instance_form').attr('userId')) : '';
		
		// call user Confirm at header.
		HeaderController.showConfirmDialogFlowiseInstance('delete_flowise_instance_form');
	}
	
	// CLEAN FIELDS FORM
	var cleanFields = function (formId) {
		logControl ? console.log('cleanFields() -> ') : '';
		
		//CLEAR OUT THE VALIDATION ERRORS
		$('#'+formId).validate().resetForm(); 
		$('#'+formId).find('input:text, input:password, input:file, select, textarea').each(function(){
			// CLEAN ALL EXCEPTS cssClass "no-remove" persistent fields
			if(!$(this).hasClass("no-remove")){$(this).val('');}
		});
		
		// CLEANING NUMBER INPUTS
		$(':input[type="number"]').val('');
		
		//CLEANING CHECKS
		$('input:checkbox').not('.no-remove').removeAttr('checked');

		// CLEAN ALERT MSG
		$('.alert-danger').hide();
		
	}
	
	var checkFlowiseInstanceNameAvailable = function (instanceId) {
		var csrf_value = $("meta[name='_csrf']").attr("content");
		var csrf_header = $("meta[name='_csrf_header']").attr("content");
		
		return $.ajax({ 
			url: '/controlpanel/flowise/check/available/'+instanceId,
			headers: {
				[csrf_header]: csrf_value
		    },
			type: 'GET',
			async: false,
			dataType: 'text', 
			contentType: 'text/plain',
			mimeType: 'text/plain',
			success: function(exists) { 
			  if(exists=="false") ontologyExist=false;
	      else ontologyExist=true;
			},
			error: function (xhr, textStatus, errorThrown) {
                console.log('a' + textStatus);
                return false;
            }
		});
	}
	
	var checkFlowiseInstanceAmountAvailable = function (instanceId) {
		var csrf_value = $("meta[name='_csrf']").attr("content");
		var csrf_header = $("meta[name='_csrf_header']").attr("content");
		
		return $.ajax({ 
			url: '/controlpanel/flowise/check/amount/'+instanceId,
			headers: {
				[csrf_header]: csrf_value
		    },
			type: 'GET',
			async: false,
			dataType: 'text', 
			contentType: 'text/plain',
			mimeType: 'text/plain',
			success: function(available) { 
			  if(available=="false") freeDomains=false;
	      else freeDomains=true;
			},
			error: function (xhr, textStatus, errorThrown) {
                console.log('a' + textStatus);
                return false;
            }
		});
	}
	
	// FORM VALIDATION
	var handleValidation = function() {
		logControl ? console.log('handleValidation() -> ') : '';
        // for more info visit the official plugin documentation: 
        // http://docs.jquery.com/Plugins/Validation
		
        var form1 = $('#flowise_instance_create_form');
		
        // INPUT MASK FOR ontology identification allow only letters, numbers
		// and -_
		$("#identification").inputmask({ regex: "[a-zA-Z0-9_-]*", greedy: false });
	
		// set current language
		currentLanguage = flowiseInstanceCreateReg.language || LANGUAGE;
		
        form1.validate({
            errorElement: 'span', //default input error message container
            errorClass: 'help-block help-block-error', // default input error message class
            focusInvalid: false, // do not focus the last invalid input
            ignore: ":hidden:not('.selectpicker, .hidden-validation')", // validate all fields including form hidden input but not selectpicker
			lang: currentLanguage,
			// validation rules
            rules: {
            	identification:	{ minlength: 5, required: true }
            },
            invalidHandler: function(event, validator) { //display error alert on form submit              
            	toastr.error(messagesForms.validation.genFormError,'');
            },
            errorPlacement: function(error, element) {				
                if 		( element.is(':checkbox'))	{ error.insertAfter(element.closest(".md-checkbox-list, .md-checkbox-inline, .checkbox-list, .checkbox-inline")); }
				else if ( element.is(':radio'))		{ error.insertAfter(element.closest(".md-radio-list, .md-radio-inline, .radio-list,.radio-inline")); }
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
               
            	//do not check if update
            	var isPut=false;
        		if($("#flowise_instance_create_form input[name='_method']").val() == 'PUT'){
        			isPut = true;
        		}
        		
            	checkFlowiseInstanceAmountAvailable($('#identification').val());
            	var error1 = $('.alert-danger');
   			 	var success1 = $('.alert-success');
   				if (freeDomains || (!freeDomains && isPut)) {
   					checkFlowiseInstanceNameAvailable($('#identification').val());
   	   		     
   	   			 	if (ontologyExist || (!ontologyExist && isPut)) {
   	   			 		// Parse limit conditions into form
   	   			 	var json =[];
   	   			 	
	   	   			var conditionLimits = $("#condiointLimits tbody tr");
	   	   			$.each(conditionLimits, function(i,item){
	   	   				if(item.id){
	   	   					//json.push({'filter': $("#"+item.id + " td")[0].innerHTML, 'limit': $("#"+item.id + "Limit").val(), 'active': $("#"+item.id + "Active").is(":checked")});
	   	   					json.push({'filter':item.id, 'socketStatus': $("#"+item.id + " td")[0].innerHTML, 'limit': $("#"+item.id + "Limit").val(), 'active': $("#"+item.id + "Active").is(":checked")});
	   	   				}
	   	   			 });
		   	   			$("<input type='hidden' value='"+JSON.stringify(json)+"' />")
				         	.attr("name", "thresholds")
				         	.attr("id", "thresholds").val(JSON.stringify(json))
				         	.appendTo("#flowise_instance_create_form");
		   	   			toastr.success(messagesForms.validation.genFormSuccess,'');
   		                form.submit();
   	   			 	} else{
   	   			 		toastr.error(flowiseInstanceCreateReg.dupError,'');
   	   			 		$('#flowiseInstanceId').closest('.form-group').addClass('has-error'); 
   	   			 	}
			 	} else{
			 		toastr.error(flowiseInstanceCreateReg.alreadyOwnsFlowiseInstances,'');
			 		$('#flowiseInstanceId').closest('.form-group').addClass('has-error'); 
			 	}
			}
        });
    }
	
	return{		

		load: function(Data) { 
			logControl ? console.log(LIB_TITLE + ': load()') : '';
			return flowiseInstanceCreateReg = Data;
		},
		// INIT() CONTROLLER INIT CALLS
		init: function(){
			logControl ? console.log(LIB_TITLE + ': init()') : '';	
			handleValidation();
		},
		// REDIRECT
		go: function(url){
			logControl ? console.log(LIB_TITLE + ': go()') : '';	
			navigateUrl(url); 
		},
		// CHECK FOR NON DUPLICATE PROPERTIES
		checkProperty: function(obj){
			var error1 = $('.alert-danger');
		     var success1 = $('.alert-success');
			if($("#flowise_instance_create_form input[name='_method']").val() == 'PUT'){
				freeDomains = true;
			} else{
				checkFlowiseInstanceNameAvailable($('#identification').val());
				if (ontologyExist) {
		             error1.hide();
				} else{
					console.log('Flowise Instance Identification is not available.');
					toastr.error(messagesForms.operations.genOpError,"Flowise instance name must be unique.");
					$('#flowiseInstanceId').closest('.form-group').addClass('has-error'); 
				}
			}
		},
		deleteFlowiseInstance: function(flowiseInstanceId){
			logControl ? console.log(LIB_TITLE + ': deleteFlowiseInstance()') : '';	
			deleteFlowiseInstanceConfirmation(flowiseInstanceId);			
		},
	};
		
}();

// AUTO INIT CONTROLLER WHEN READY
jQuery(document).ready(function() {
	
	// GLOBAL JSON AND CODE EDITOR INSTANCES
	var editor;
	var aceEditor;
	var schema = ''; // current schema json string var
		
	FlowiseInstanceCreateController.load(flowiseInstanceCreateJson);
	
	// AUTO INIT CONTROLLER.
	FlowiseInstanceCreateController.init();
});

	