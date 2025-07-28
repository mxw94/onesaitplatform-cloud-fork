var applyTheme = function (){	 
		 
		fetch("/controlpanel/themes/getThemeJson", {
		    method: "GET"
		   
		})
		    .then(response => {
		        if (!response.ok) {
		            throw new Error(`HTTP error! status: ${response.status}`);
		        }
		        return response.json();
		    })
		    .then(data => {
				if(data.LOGIN_IMAGE){
					var base64Image = "data:image/png;base64,"+data.LOGIN_IMAGE;
					var imgElement = document.getElementById("logo");
					imgElement.src = base64Image;
				}else{
					var imagePath = "/controlpanel/static/images/logoOnesait.svg";
					var imgElement = document.getElementById("logo");
					imgElement.src = imagePath;
				}
				if(data.FOOTER_TEXT){					
					document.getElementById("footer-app").innerHTML = data.FOOTER_TEXT;
				}else{
					if(typeof appFooter !== 'undefined' && appFooter!=null && appFooter.length>0){
					 	appFooter=appFooter+' '+new Date().getFullYear(); 	 	
					 	document.getElementById("footer-app").innerHTML = appFooter;
					 }
				}
				if(data.CSS){
					var css = data.CSS;
					var headerStyle = document.getElementById("headerStyle");
					headerStyle.innerHTML += css;
				}
		         
		    })
		    .catch(error => {
		        console.error("Fetch error:", error);
		    });
	}