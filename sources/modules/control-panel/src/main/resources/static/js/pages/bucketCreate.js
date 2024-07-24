var authorizationsArr = []; // add authorizations
var authorizationUpdateArr = []; // get authorizations of the ontology
var authorizationsIds = []; // get authorizations ids for actions
var authorizationObj = {}; // object to receive authorizations responses.

var BucketCreateController = function() {

	var LIB_TITLE = 'Bucket Controller';
	var logControl = 1;
	var LANGUAGE = ['es'];
	var currentLanguage = ''; // loaded from template.	
	var mountableModel2 = $('#bucket_autthorizations').find('tr.authorization-model')[0].outerHTML;

	
	var authorization = function(action, user, accesstype, btn) {
		logControl ? console.log('|---> authorization()') : '';
		var response = {};
		
		if (action === 'insert') {
			var propAuth = { "users": user, "accesstypes": accesstype };
			authorizationsArr.push(propAuth);
			// TO-HTML
			if ($('#authorizations').attr('data-loaded') === 'true') {
				$('#bucket_autthorizations > tbody').html("");
				$('#bucket_autthorizations > tbody').append(mountableModel2);
			}
			console.log('authorizationsArr: ' + authorizationsArr.length + ' Arr: ' + JSON.stringify(authorizationsArr));
			$('#bucket_autthorizations').mounTable(authorizationsArr, {
				model: '.authorization-model',
				noDebug: false
			});

			// hide info , disable user and show table
			$('#alert-authorizations').toggle($('#alert-authorizations').hasClass('hide'));
			$("#users").selectpicker('deselectAll');
			$("#users option[value='" + user + "']").prop('disabled', true);
			$("#users").selectpicker('refresh');
			$('#authorizations').removeClass('hide');
			$('#authorizations').attr('data-loaded', true);

			showHideImageTableAuthorization();
		}


		if (action === 'delete') {

			authorizationsArr = authorizationsArr.filter(item => item.users != user)
			//authorizationsArr.splice(user, 1);
			// refresh interface				

			$(btn).closest('tr').remove();
			$("#users option[value='" + user + "']").prop('disabled', false);
			$("#users").selectpicker('deselectAll');
			$("#users").selectpicker('refresh');
			if (authorizationsArr.length == 0) {
				if (!$('#alert-authorizations').is(':visible')) {
					$('#alert-authorizations').show();
				}
				$('#authorizations').addClass('hide');
			}
			showHideImageTableAuthorization();
			refreshTable();
		}
	};

	function showHideImageTableAuthorization() {
		if (typeof $('#bucket_autthorizations > tbody > tr').length == 'undefined' || $('#bucket_autthorizations > tbody > tr').length == 0 || $('#bucket_autthorizations > tbody > tr > td > input')[0].value == '') {
			$('#imageNoElementsOnTable').show();
		} else {
			$('#imageNoElementsOnTable').hide();
		}
	}

	var refreshTable = function() {

		if (authorizationsArr.length != 0) {
			oTable.clear();
			oTable.destroy();
		}
		// TO-HTML

		$('#bucket_autthorizations > tbody').html("");
		$('#bucket_autthorizations > tbody').append(mountableModel2);


		$('#bucket_autthorizations').mounTable(authorizationsArr, {
			model: '.authorization-model',
			noDebug: false
		});

		// hide info , disable user and show table
		$('#alert-authorizations').toggle($('#alert-authorizations').hasClass('hide'));
		$("#users").selectpicker('deselectAll');
		$("#users").selectpicker('refresh');

		if (authorizationsArr.length != 0) {
			initTable();
		}

		$('#authorizations').removeClass('hide');
		$('#authorizations').attr('data-loaded', true);
		showHideImageTableAuthorization();
	}

	var initTable = function() {
		oTable = $('#bucket_autthorizations').DataTable({
			columnDefs: [
				{
					targets: [0, 2],
					type: 'string',
					render: function(data, type, full, meta) {
						if (type === 'filter' || type === 'sort') {
							var api = new $.fn.dataTable.Api(meta.settings);
							var td = api.cell({ row: meta.row, column: meta.col }).node();
							data = $('select, input[type="text"]', td).val();
							if (!data) {
								if (td.val) {
									data = td.val;
								} else {
									data = td.innerHTML;
								}
							}
						}
						return data;
					}
				}
			]
		});

		$('#bucket_autthorizations_wrapper div.dataTables_filter').addClass('hide');
		$('#bucket_autthorizations_wrapper > div.row').addClass('hide');

		$('#search-on-title').append($('#bucket_autthorizations_wrapper div.dataTables_filter > label > input'));
		$('#search-on-title > input').css('height', 'auto');
		$('#search-on-title > input').removeClass('input-xsmall')

		if ($("#search-on-title").children().length > 2) {
			$("#search-on-title").find('input:first').remove();
		}

	}

	// DEFAULT PARAMETERS, VAR, CONSTS.
	var APPNAME = 'onesait Platform Control Panel';
	var LIB_TITLE = 'Menu Controller';
	var logControl = 1;
	var LANGUAGE = ['es'];
	var currentLanguage = ''; // loaded from template.
	var currentFormat = '' // date format depends on currentLanguage.
	var internalFormat = 'yyyy/mm/dd';
	var internalLanguage = 'en';


	// REDIRECT URL
	var navigateUrl = function(url) {
		window.location.href = url;
	}

	// CLEAN FIELDS FORM
	var cleanFields = function(formId) {
		console.log('cleanFields() -> ');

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
	}

	// INIT TEMPLATE ELEMENTS
	var initTemplateElements = function() {
		logControl ? console.log('initTemplateElements() -> resetForm') : '';
		// Reset form
		$('#resetBtn').on('click', function() {
			cleanFields('bucket_create_form');
		});

		// Fields OnBlur validation

		$('input,textarea,select:visible').filter('[required]').bind('blur', function(ev) { // fires on every blur
			$('.form').validate().element('#' + event.target.id);                // checks form for validity
		});
	}
	var handleValidation = function() {
		logControl ? console.log('handleValidation() -> ') : '';
        // for more info visit the official plugin documentation: 
        // http://docs.jquery.com/Plugins/Validation
		
        var form1 = $('#bucket_create_form');
       
		
					
		// set current language
		currentLanguage = bucketCreateJson.language || LANGUAGE;
		
        form1.validate({
            errorElement: 'span', //default input error message container
            errorClass: 'help-block help-block-error', // default input error message class
            focusInvalid: false, // do not focus the last invalid input
            ignore: ":hidden:not('.selectpicker, .hidden-validation')", // validate all fields including form hidden input but not selectpicker
			lang: currentLanguage,			
			// validation rules
            rules: {				
                identification:	{ minlength: 5, required: true },
				description:	{ minlength: 5, required: true }
            },
            invalidHandler: function(event, validator) { //display error alert on form submit  

            	toastr.error(messagesForms.validation.genFormError,'');
            },
            errorPlacement: function(error, element) {				
                if 		( element.is(':checkbox'))	{ error.insertAfter(element.closest(".md-checkbox-list, .md-checkbox-inline, .checkbox-list, .checkbox-inline")); }
				else if ( element.is(':radio'))		{ error.insertAfter(element.closest(".md-radio-list, .md-radio-inline, .radio-list,.radio-inline")); }
				else if ( element.is(':hidden'))	{ 
					if ($('#datamodelid').val() === '') { $('#datamodelError').removeClass('hide');} 					
				}				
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

				var formAux = $('#bucket_aux_create_form');
				$('#identification_aux').val($('#identification').val());
				$('#description_aux').val($('#description').val());
				$('#name_aux').val($('#bucket_name').val());
				$('#path_aux').val($('#bucket_path').val());
				$('#authorizations_aux').val(JSON.stringify(tableToObj(document.getElementById('bucket_autthorizations'))));

				formAux.attr("action", "?" + csrfParameter + "=" + csrfValue)
				toastr.success(messagesForms.validation.genFormSuccess, '');

				formAux.submit();

			}
        });
    }
	
	var tableToObj = function( table ) {		
	    var trs = table.rows,
	        trl = trs.length,
	        i = 0,
	        j = 0,
	        keys = ["users","accesstypes"],
	        obj, ret = [];

	    for (; i < trl; i++) {
	        if (i > 0) {
	        	 if(trs[i].children.length>0){
		            obj = {};
		           
		            for (j = 0; j < trs[i].children.length-1; j++) {
		                obj[keys[j]] = trs[i].children[j].children[0].value;
		            }
		            ret.push(obj);
	        	 }
	        }
	    }
	    //validation
	    
	    for (var k = ret.length-1; k >=0 ; k--) {
	    	if(ret[k].users === null || ret[k].users.length===0){
	    		ret.splice(k, 1);
	    	}
	    }
	    return ret;
	};

	var initAccess = function() {

		//authorizationsArr
		var authoriz = JSON.parse(bucketCreateJson.authorizationsSaved);
		var users = bucketCreateJson.users;
		if (authoriz != null) {
			for (var i = 0; i < authoriz.length; i++) {
				for (var j = 0; j < users.length; j++) {
					if (authoriz[i].users === users[j].userId) {
						authoriz[i].description = users[j].userId;
						break;
					}
				}
			}

			for (var i = 0; i < authoriz.length; i++) {
				authorization('insert', authoriz[i].users, authoriz[i].description, authoriz[i].accesstypes, '');
			}
		}
	}

	// CONTROLLER PUBLIC FUNCTIONS
	return {
		//Authorization methods
		getAuthorizationController: function() {
			return authorization;
		},

		// ALL OK, THEN SUBMIT.
		

		// LOAD() JSON LOAD FROM TEMPLATE TO CONTROLLER
		load: function(Data) {
			logControl ? console.log(LIB_TITLE + ': load()') : '';
			return deviceCreateReg = Data;
		},

		// INIT() CONTROLLER INIT CALLS
		init: function() {
			logControl ? console.log(LIB_TITLE + ': init()') : '';
			handleValidation();
			initTemplateElements();
			initAccess();
			initTable();

		},
		// REDIRECT

		insertAuthorization: function() {
			logControl ? console.log(LIB_TITLE + ': insertAuthorization()') : '';
			existe = false;
			// UPDATE MODE ONLY AND VALUES on user and accesstype

			if (($('#users').val() !== '') && ($("#users option:selected").attr('disabled') !== 'disabled') && ($('#accesstypes').val() !== '')) {

				// AJAX INSERT (ACTION,ONTOLOGYID,USER,ACCESSTYPE) returns object with data.
				authorization('insert', $('#users').val(), $('#accesstypes').val(), '');
				refreshTable();

			} else {

				if ($('#users').val() == '') {
					toastr.error(messagesForms.validation.genFormError, '');
				} else {

					if ($("#bucket_autthorizations > tbody > tr").size() > 0) {
						$("#bucket_autthorizations > tbody > tr").each(

							function() {
								let fila = $(this).children().eq(0);
								if (fila.children().eq(0).val() == $('#users').val()) {
									existe = true;
								}
							}
						);
					}
					if (!existe) {
						toastr.warning(messagesForms.validation.genOpexist, '');
					}
				}
			}
		},

		// REMOVE authorization
		removeAuthorization: function(obj) {
			logControl ? console.log(LIB_TITLE + ': removeAuthorization()') : '';

			var selUser = $(obj).closest('tr').find("input[name='users\\[\\]']").val();
			authorization('delete', selUser, '', '', obj);
		},

		go: function(url) {
			logControl ? console.log(LIB_TITLE + ': go()') : '';
			navigateUrl(url);
		},
	};
}();

// AUTO INIT CONTROLLER WHEN READY
jQuery(document).ready(function() {

	// LOADING JSON DATA FROM THE TEMPLATE (CONST, i18, ...)
	BucketCreateController.load(bucketCreateJson);

	// AUTO INIT CONTROLLER.
	BucketCreateController.init();
});
