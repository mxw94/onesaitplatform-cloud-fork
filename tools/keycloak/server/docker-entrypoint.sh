#!/bin/bash

echo "Looking for plugins on PLUGIN_URI variable"
i=0
if [ -z "$PLUGIN_URI" ]
then
      echo "No plugins found"
else

      echo "Loading Plugins..."
	  IFS=';' read -ra plugins <<< "$PLUGIN_URI"
	  for plugin in "${plugins[@]}"
	  do
		  echo "Plugin found on '$plugin'"
	    wget -O /opt/keycloak/providers/plugin-$i.jar $plugin
      ((i+=1))
	  done

fi

if [ -z "$THEMES_URI" ]
then
      echo "No themes found"
else

    echo "Loading Themes..."
	  IFS=';' read -ra themes <<< "$THEMES_URI"
	  for theme in "${themes[@]}"
	  do
		  echo "Theme found on '$theme'"
	    wget -O /tmp/theme-$i.zip $theme
      cd /opt/keycloak/themes
      unzip /tmp/theme-$i.zip
      ((i+=1))
	  done

fi

/opt/keycloak/bin/kc.sh start --features=scripts

exit 0
