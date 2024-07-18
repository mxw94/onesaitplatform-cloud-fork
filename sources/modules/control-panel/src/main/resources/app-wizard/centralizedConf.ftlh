[
  {
    "realmId": "${realmId}",
    "clientId": "${realmId}",
    "secret": "${secret}",
    "title": "${title}",
    "i18n": "${i18n}",
    "project": "${project}",
    "productInfo": {
      "suite": "${suite}",
      "product": "${product}",
      "productModule": " ",
      "secondary": false,
      "negative": false,
      "simple": false,
      "onesait": false,
      "accentBlock": false
    },
    "pluginsOpts": {
      "filterDatasources": {}
    },
    "appVersion": 0,
    "customization": {
      "showActiveFilters": false,
      "showFilters": false,
      "showFavorites": false,
      "user": {
        "showTheme": false,
        "showLanguage": true
      },
      "styles": {
        "--color-bg-interactive": "#2e4454",
        "--color-border-interactive": "#2e4454",
        "--color-bg-interactive-soft": "#2e4454",
        "--color-bg-hover-2": "#c8e0de"
      }
    },
    "globalFilters": [
    ],
    <#if initialNavigationType?has_content && initialNavigationId?has_content>
    "initialNavigation": {
     "type": "${initialNavigationType}",
      "id": "${initialNavigationId}"
    },
    </#if>
    "navigationAllowed": [
    <#list navigationAlloweds as navigationAllowed>
      {
        "role": "${navigationAllowed.role}",
        "components": [
          ${navigationAllowed.components} <#-- list of components with double quotes and commas -->
        ]
      },
      </#list>
    ],
    "navigation": {
      <#list navigations as navigation>     
      "${navigation.identification}": {
        "cssClass": "my-custom-class",
        "langs": {
          "es": "",
          "en": ""
        },
        "icon": "${navigation.icon}",
        "type": "${navigation.type}",
        "${navigation.componentIdOrdashboardId}": "${navigation.identification}",
        "to": "${navigation.path}"
      },  
      </#list>   
    }
  }
]