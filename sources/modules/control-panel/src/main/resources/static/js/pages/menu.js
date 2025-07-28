var MenuController = (function () {
  // DEFAULT PARAMETERS, VAR, CONSTS.
  var APPNAME = "onesait Platform Control Panel";
  var LIB_TITLE = "Menu Controller";
  var logControl = 0;
  var LANGUAGE = ["es"];
  var currentLanguage = ""; // loaded from template.

  // CONTROLLER PRIVATE FUNCTIONS

  // LOAD MENU INFORMATION FROM USER-ROLE
  // get SERVER-JSON from header.html -> headerReg.menu and CREATE HTML MENU.
  var consoleMenu = function () {
    logControl
      ? console.log("|---> consoleMenu() -> Creating HTML Console Menu")
      : "";

    var menu_HTML = "",
      submenu_HTML = "",
      markUp_HTML = "",
      page_LANG = "",
      menu_LANG = "",
      heading = ("".icon = "icomoon"),
      submenus = false;

    // NO-DATA NO-FUN!
    if (!menuReg) {
      $.alert({ title: "MENU ERROR!", content: "No Menu Data!" });
      return false;
    }

    // GET JSON FROM CONTROLLER LOAD()
    var menuJson = menuReg;

    // GET CURRENT LANGUAGE OR 'ES'.
    page_LANG = currentLanguage || LANGUAGE;
    menu_LANG = page_LANG.toString().toUpperCase();

    logControl
      ? console.log(
          "     |---> menu: " +
            menuJson.menu +
            " NoSession Path: " +
            menuJson.noSession +
            " Rol: " +
            menuJson.rol +
            " Navigation Objects: " +
            menuJson.navigation.length +
            " Language: " +
            menu_LANG
        )
      : "";

    // NAV-ITEM MAIN LOOP
    var navItemsArr = menuJson.navigation;
    const menuContainer = document.querySelector(".menu-items-box");

    menuContainer.addEventListener("scroll", function () {
      navItemsArr.forEach(function (item) {
        findAndApplyTopPosition(item.id, "scroll");
      });
    });
    navItemsArr.map(function (item, index) {
      // CLEAN VARS FOR EACH LOOP.
      markUp_HTML = menu_HTML = submenu_HTML = "";
      logControl
        ? console.log(
            "     |---> navItem-" +
              index +
              "Item: " +
              item.title.ES +
              ";  Submenus: " +
              item.submenu.length +
              " " +
              submenus
          )
        : "";
        
		if(item.active){
	      if (hasSubmenus(item)) {
	        submenus = true;
	        menu_HTML +=
	          '<li id="nav-' +
	          item.id +
	          '" class="nav-item">' +
	          '	<a style="display:flex;   align-items: center;" class="nav-link dropdown-toggle tooltips" data-toggle="dropdown" data-placement="right"  data-original-title="' +
	          item.title[menu_LANG] +
	          '">' +
	          '		<div class="menu-item-box" ><i class="' +
	          item.icon +
	          '"></i>' +
	          '		<span class="title">' +
	          item.title[menu_LANG] +
	          "</span></div>" +
	          '		<span class="arrow"></span>' +
	          "	</a>" +
	          '	<ul  class="dropdown-menu ">';
	
	        //Add a info on title on submenu
	
	        menu_HTML +=
	          '<li class="info-parent-submenu">' + item.title[menu_LANG] + "</li>";
	
	        // SUB-NAV-ITEM LOOP
	        item.submenu.map(function (subitem, subindex) {
	          if (subitem.active) {
	            if (item.id == "favorites" && subitem.id == "applications") {
	              submenu_HTML +=
	                '<li class="nav-item">' +
	                '	<a href="' +
	                subitem.url +
	                '"' + 
	                tagForOpenMode(subitem.openMode) +
	                ' class="nav-link nav-toggle">' +
	                '		<i class=""></i>' +
	                '		<span class="title">' +
	                subitem.title[menu_LANG] +
	                "</span>" +
	                "	</a>" +
	                "</li>";
	            } else {
	              if (hasInternalMenus(subitem)) {
	                var internals = [];
	                subitem.internalmenu.map(function (
	                  internalitem,
	                  internalindex
	                ) {
	                  internals.push(internalitem.title[menu_LANG]);
	                });
	                submenu_HTML +=
	                  '<li class="nav-item">' +
	                  '	<a href="' +
	                  subitem.url +
	                  '"' + 
	                  tagForOpenMode(subitem.openMode) +
	                  ' class="nav-link nav-toggle">' +
	                  '		<i class=""></i>' +
	                  '		<span class="title">' +
	                  subitem.title[menu_LANG] +
	                  "</span>" +
	                  '		<span class="title-internal hidden">' +
	                  internals +
	                  "</span>" +
	                  "	</a>" +
	                  "</li>";
	              } else {
	                submenu_HTML +=
	                  '<li class="nav-item">' +
	                  '	<a href="' +
	                  subitem.url +
	                  '"' + 
	                  tagForOpenMode(subitem.openMode) +
	                  '  class="nav-link nav-toggle">' +
	                  '		<i class="' +
	                  subitem.icon +
	                  '"></i>' +
	                  '		<span class="title">' +
	                  subitem.title[menu_LANG] +
	                  "</span>" +
	                  "	</a>" +
	                  "</li>";
	              }
	            }
	
	            logControl
	              ? console.log(
	                  "     |---> sub navItem-" +
	                    subindex +
	                    "; SubItem: " +
	                    subitem.title[menu_LANG] +
	                    "."
	                )
	              : "";
	          }
	        });
	        // add submenus and close submenu ul of nav-item.
	        menu_HTML += submenu_HTML + "	</ul>" + "</li>";
	
	        // ADD TO FINAL MARKUP AND APPENTO MENU (.page-sidebar-menu)
	        markUp_HTML += menu_HTML;
	        $(markUp_HTML).appendTo($(".page-sidebar-menu"));
	        findAndApplyTopPosition(item.id);
      } else {
        // NAV-ITEM WITHOUT SUBMENU
        submenus = false;
        // CHECK FOR SEPARATOR -> MENU WITHOUT SUBMENUS AND NULL LINK
		
		if(item.id==='divider'){
			menu_HTML += `<li class="nav-item nav-item-divider">&nbsp;</li>`;
		}else {
        if (item.url === "") {
          icon = item.icon !== "" ? item.icon : icon;
          heading =
            item.title[menu_LANG] === ""
              ? '<i class="' + icon + '"></i>'
              : item.title[menu_LANG];
          menu_HTML +=
            '<li  class="heading text-center">' +
            '	<h3 class="uppercase titleHeading"> ' +
            heading +
            "</h3>" +
            "</li>";
        } else {
          menu_HTML +=
            '<li id="nav-' +
            item.id +
            '" class="nav-item">' +
            '	<a style="display:flex" href="' +
            item.url +
            '"' + 
	        tagForOpenMode(item.openMode) +
			'class="nav-link nav-toggle" data-placement="right" data-toggle="tooltip" title="' +
            item.title[menu_LANG] +
            '">' +
            '<div class="menu-item-box">' +
            '		<i class="' +
            item.icon +
            '"></i>' +
            '		<span class="title">' +
            item.title[menu_LANG] +
            "</span>" +
            "</div>" +
            "	</a>" +
            "</li>";
        }
		}
        // ADD AND APPENTO MENU (.page-sidebar-menu)
        $(menu_HTML).appendTo($(".page-sidebar-menu"));
      }
      }
    });
    // SET ACTIVE NAV.

    setActiveNavItem();
    $(".nav-item").on("click", function () {
      var itemId = $(this).attr("id");
      // Llamar a la función para calcular y aplicar la posición superior del menú desplegable
      if (itemId) {
        findAndApplyTopPosition(itemId, "click");
      }
    });
  };

  async function findAndApplyTopPosition(itemId, mode) {
    const itemRealId = mode === "scroll" ? "nav-" + itemId : itemId;
    const parentElement = document.getElementById(itemRealId);
    setTimeout(() => {
      if (parentElement) {
        const submenu = parentElement.querySelector("ul");

        const parentRect = parentElement.getBoundingClientRect();
        const bottomSpace = window.innerHeight - parentRect.bottom;
        const topPosition = parentRect.top + window.scrollY;
        if (submenu?.clientHeight) {
          if (bottomSpace < submenu.clientHeight) {
            const requiredTop =
              topPosition - (submenu.clientHeight - bottomSpace);
            submenu.style.top = (requiredTop < 0 ? 0 : requiredTop) + "px";
          } else {
            submenu.style.top = topPosition + "px";
          }

          submenu.style.left = "63px";
          submenu.style.padding = "0";
        }
      }
    }, 50);
  }

  // AUX. CHECK IF A NAV-ITEM HAD SUBMENU ITEMS
  var hasSubmenus = function (item) {
	var checkSubmenus = item.submenu.length > 0 ? true : false;
    return checkSubmenus;
  };

  // AUX. CHECK IF A NAV-ITEM HAD INTERNAL MENU ITEMS
  var hasInternalMenus = function (item) {
    if (item.internalmenu != null) {
      var checkInternalMenus = item.internalmenu.length > 0 ? true : false;
      return checkInternalMenus;
    } else {
      return false;
    }
  };

  // AUX. GET CURRENT PAGE URL AND DETECT ACTIVE NAV-ITEM
  var setActiveNavItem = function () {
    logControl
      ? console.log(
          "|---> setActiveNavItem() -> Setting current nav-item Active"
        )
      : "";

    var currentPath = window.location.pathname;
    logControl ? console.log("|---> CURRENT PATH: " + currentPath) : "";

    // CHECK FIRST NAV (HOME) EXCEP.
    firstMenu = $(
      ".page-sidebar-menu > li.nav-item.start  > a.nav-link.nav-toggle"
    );
    if (currentPath === "/controlpanel/main") {
      firstMenu.closest("li.nav-item").addClass("open active");
      return false;
    } else {
      firstMenu.closest("li.nav-item").removeClass("open active");
    }
    if (currentPath.includes("/controlpanel/projects")) {
      const navApplications = $("#nav-applications");
      navApplications.closest("li.nav-item").addClass("active");
    }
    // GET ALL NAVS, THEN CHECK URL vs. CURRENT PATH --> ACTIVE.
    var allMenus = $(
      ".page-sidebar-menu >  li.nav-item  >  ul > li.nav-item > a.nav-link.nav-toggle"
    );

    allMenus.each(function (ilink, navlink) {
      $(".page-sidebar-menu > li.nav-item > ul > li > a ").each(function (
        index,
        navLink
      ) {
        var navItem = $(this);
        var navUrl = navItem.attr("href");

        // Extract the central part of the URL

		var navSplitCP = navUrl.split("/controlpanel/");
		if (navSplitCP.length > 1) {
			var centralPart = navSplitCP[1].split("/")[0];	
		}
		
		if ((navUrl.startsWith('/controlpanel/hub/') || navUrl.startsWith('/controlpanel/module/'))
		  && currentPath === navUrl) {
		  navItem.closest("li.nav-item").addClass("active");
		  currentLi = navItem.closest("li.nav-item");
		  currentNav = currentLi.parents(".nav-item");

		  // APPLY ACTIVE CLASSES
		  currentLi.addClass("active open");
		  currentNav.addClass("active open");
		  currentNav.find(".arrow").addClass("open");
		  return false;
		}
		
		if((currentPath.indexOf("versioning")  !== -1 || currentPath.indexOf("bundles") !== -1)  && currentPath === navUrl){
			// Add active class to the current navigation item
          navItem.closest("li.nav-item").addClass("active");
          currentLi = $(this).closest("li.nav-item");
          currentNav = currentLi.parents(".nav-item");

          // APPLY ACTIVE CLASSES
          currentLi.addClass("active open");
          currentNav.addClass("active open");
          currentNav.find(".arrow").addClass("open");
          return false;
		}

        // Check if the current path includes the central part of the navigation URL
       if (currentPath.indexOf("versioning") === -1 && currentPath.indexOf("bundles") === -1 && currentPath.includes(centralPart) && !(navUrl.startsWith('/controlpanel/hub/') || navUrl.startsWith('/controlpanel/module/'))) {
          // Add active class to the current navigation item
          navItem.closest("li.nav-item").addClass("active");
          currentLi = $(this).closest("li.nav-item");
          currentNav = currentLi.parents(".nav-item");

          // APPLY ACTIVE CLASSES
          currentLi.addClass("active open");
          currentNav.addClass("active open");
          currentNav.find(".arrow").addClass("open");
          return false;
        }
      });
    });
  };
  
  // AUX. HTML TAGS FOR OPENMODE TYPE
  var tagForOpenMode = function (openMode) {
	  switch (openMode) {
		  case "tab": 
		  	return ' target="_blank" ';
		  case "iframe":
			return ""
		  default:
			//Def normal mode
			return "";
	  }
  }

  // CONTROLLER PUBLIC FUNCTIONS
  return {
    // LOAD() JSON LOAD FROM TEMPLATE TO CONTROLLER
    load: function (Data) {
      logControl ? console.log(LIB_TITLE + ": load()") : "";
      return (menuReg = Data);
    },

    lang: function (lang) {
      logControl ? console.log(LIB_TITLE + ": lang()") : "";
      logControl
        ? console.log(
            "|---> lang() -> assign current Language to Console Menu: " + lang
          )
        : "";
      return (currentLanguage = lang);
    },

    // INIT() CONTROLLER INIT CALLS
    init: function () {
      logControl ? console.log(LIB_TITLE + ": init()") : "";

      // load menu (role)
      consoleMenu();

      // INICIALIZACIÓN DE BUSCADORES LIVE-SEARCH
      $("#search-query").on('input', function () {
        var searchValue = $(this).val().toLowerCase();

        var parentMenus = $(
          ".page-sidebar-menu > li.nav-item > a.nav-toggle > div.menu-item-box > span.title"
        );
		 
		 
		
        parentMenus.each(function (index) {
          if (
            $(this).text().toLowerCase() == "applications" &&
            $(this).text().toLowerCase().includes(searchValue)
          ) {
            logControl
              ? console.log($(this).text() + " - " + searchValue + "-> SI")
              : "";
            $(this).parents("li.nav-item").show();
          } else if (
            $(this).text().toLowerCase() == "applications" &&
            !$(this).text().toLowerCase().includes(searchValue)
          ) {
            $(this).parents("li.nav-item").hide();
          }
        });

        // selector para coger todos los span donde están los títulos de los menus.
        var Menus = $(
          ".page-sidebar-menu > li.nav-item   > ul.sub-menu  > li.nav-item > a.nav-link.nav-toggle >  span.title"
        );
		
        // live-search
        var matchProjects = "";
        if (searchValue !== "") {
			$(".page-sidebar-menu > li.nav-item.nav-item-divider").hide();
          Menus.each(function (index) {
            var menuTitle = $(this).text().toLowerCase();
            if (menuTitle.includes(searchValue)) {
              //lo incluye: hacemos algo para remarcar el título o lo que se nos ocurra, o nada.
              logControl
                ? console.log($(this).text() + " - " + searchValue + "-> SI")
                : "";
              $(this)
                .parents("li.nav-item > ul.sub-menu  > li.nav-item")
                .show();
            } else {
              // no lo incluye
              logControl
                ? console.log($(this).text() + " - " + searchValue + " -> NO")
                : "";
              $(this)
                .parents("li.nav-item > ul.sub-menu  > li.nav-item")
                .hide();
            }
          });
          } else {
			$(".page-sidebar-menu > li.nav-item.nav-item-divider").show();
       		 Menus.parents("li.nav-item > ul.sub-menu > li.nav-item").show();
       	  }

          // CONTROL DE MENUS PPALES completamente ocultos
          var submenus = $(".page-sidebar-menu > li.nav-item > ul.sub-menu");
          submenus.each(function (index) {
            logControl
              ? console.log(
                  index +
                    " totales: " +
                    $(this).children().length +
                    " ocultos: " +
                    $(this).children('li[style*="display: none"]').length
                )
              : "";
            if (
              $(this).children().length ==
              $(this).children('li[style*="display: none"]').length
            ) {
              $(this).parent("li.nav-item").addClass("hided").hide();
            } else {
              $(this).parent("li.nav-item").removeClass("hided").show();
            }
          });

          var internalMenus = $(
            ".page-sidebar-menu > li.nav-item > ul.sub-menu  > li.nav-item > a.nav-link.nav-toggle > span.title-internal"
          );
          internalMenus.each(function (index) {
            var internalMenuTitle = $(this).text().toLowerCase();
            if (internalMenuTitle.includes(searchValue)) {
              //lo incluye: hacemos algo para remarcar el título o lo que se nos ocurra, o nada.
              logControl
                ? console.log($(this).text() + " - " + searchValue + "-> SI")
                : "";
              $(this)
                .parents("li.nav-item > ul.sub-menu  > li.nav-item")
                .show();
              $(this).parents("li.nav-item").removeClass("hided").show();
            }
         });
      });
    },
  };
})();

// AUTO INIT CONTROLLER WHEN READY
jQuery(document).ready(function () {
  // LOADING JSON DATA FROM THE TEMPLATE (CONST, i18, ...)
  MenuController.load(menuJson);
  // LOADING CURRENT LANGUAGE FROM THE TEMPLATE
  MenuController.lang(currentLanguage);
  // AUTO INIT CONTROLLER.
  MenuController.init();
});
