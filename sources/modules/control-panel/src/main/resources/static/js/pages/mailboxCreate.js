var mailboxCreateController = function(){
	
	// DEFAULT PARAMETERS, VAR, CONSTS
	var APPNAME = 'onesait Platform Control Panel'; 
	var LIB_TITLE = 'Mailbox Controller';
	logControl = 1;
	var LANGUAGE = ['es'];
	var currentLanguage = ''; // loaded from template.	
	var internalLanguage = 'en';
	
    var form1 = $('#form-mailbox');
	
	// CONTROLLER PRIVATE FUNCTIONS
	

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
            	identification:		{required: true, minlength: 5},
            	description:		{required: true, minlength: 5},
            	host:		{required: true},
            	port:		{required: true, digits: true },
            	mail:		{required: true, email: true}
            },
            messages: {
            	identification: 	{required: mailboxCreateJson.validform.emptyfields, minlength: mailboxCreateJson.validform.minLength},
            	description:		{required: mailboxCreateJson.validform.emptyfields, minlength: mailboxCreateJson.validform.minLength},
            	host:		{required: mailboxCreateJson.validform.emptyfields},
            	port:		{required: mailboxCreateJson.validform.emptyfields, digits: mailboxCreateJson.validform.validNumber},
            	mail:		{required: mailboxCreateJson.validform.emptyfields, email: mailboxCreateJson.validform.mail}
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
            	toastr.success(messagesForms.validation.genFormSuccess,'');
            	$('#credentialsMaintain').val($("#maintainCredentials").is(":checked"));
                form.submit();
            }
        });
    }
	
	// REDIRECT URL
	var navigateUrl = function(url){
		window.location.href = url; 
	}
	
	// CLEAN FIELDS FORM
	var cleanFields = function (formId) {
		
		//CLEAR OUT THE VALIDATION ERRORS
		$('#'+formId).validate().resetForm(); 
		$('#'+formId).find('input:text, input:password, input:file, select, textarea').each(function(){
			// CLEAN ALL EXCEPTS cssClass "no-remove" persistent fields
			if(!$(this).hasClass("no-remove")){$(this).val('');}
		});
		  $('#timeout').val(0);
		  $('#connectionTimeout').val(0);
		  $('#writeTimeout').val(0);
		  
		// CLEAN ALERT MSG
		$('.alert-danger').hide();
	}
	
	// INIT TEMPLATE ELEMENTS
	var initTemplateElements = function(){
		logControl ? console.log('initTemplateElements() -> resetForm') : '';

		// Reset form
		$('#resetBtn').on('click',function(){ 
			cleanFields('form-mailbox');
		});	
		
		// Fields OnBlur validation
		
		$('input,textarea,select:visible').filter('[required]').bind('blur', function (ev) { // fires on every blur
			$('.form').validate().element('#' + event.target.id);                // checks form for validity
		});
		
		$('#auth').on('change', function(){
			if($('#auth').is(":checked")){
				$('#authDiv').removeClass('hidden');
			}else{
				$('#authDiv').addClass('hidden');
				$('#username').val('');
				$('#password').val('');
				$('#starTtlsEnable').removeAttr('checked');
			}
		});
		
		$('#maintainCredentials').on("click", function(){
			if($('#maintainCredentials').is(":checked")){
				$("#div-credentials").hide();
				$('#credentials-text').show();
				$('.switch').attr('style',"margin-top:5px");
			}else{
				$("#div-credentials").show();
				$('#credentials-text').hide();
				$('.switch').attr('style',"margin-top:30px");
			}
		})
		
		// INSERT MODE ACTIONS (ontologyCreateReg.actionMode = NULL )
		if ( mailboxCreateReg.actionMode === null){
			logControl ? console.log('|---> Action-mode: INSERT') : '';
			
		}
		// EDIT MODE ACTION
		else {
			logControl ? console.log('|---> Action-mode: UPDATE') : '';
			
			if ( mailboxCreateReg.auth){
				$('#authDiv').removeClass('hidden');
			}
			
			$('#maintainCredentials').trigger('click');
			$("#div-credentials").hide();
		}
		
	}
	
	// CONTROLLER PUBLIC FUNCTIONS
	return{
		// LOAD() JSON LOAD FROM TEMPLATE TO CONTROLLER
		load: function(Data) { 
			logControl ? console.log(LIB_TITLE + ': load()') : '';
			return mailboxCreateReg = Data;
		},
		
		// INIT() CONTROLLER INIT CALLS
		init: function(){
			logControl ? console.log(LIB_TITLE + ': init()') : '';
			initTemplateElements();
			handleValidation();
		},
		
		// REDIRECT
		go: function(url){
			logControl ? console.log(LIB_TITLE + ': go()') : '';	
			navigateUrl(url); 
		},
		submitform: function(){
			$("#form-mailbox").submit();
		}
	};
	
}();


//AUTO INIT CONTROLLER WHEN READY
jQuery(document).ready(function() {
	
	// LOADING JSON DATA FROM THE TEMPLATE (CONST, i18, ...)
	mailboxCreateController.load(mailboxCreateJson);	
		
	// AUTO INIT CONTROLLER.
	mailboxCreateController.init();
	
});