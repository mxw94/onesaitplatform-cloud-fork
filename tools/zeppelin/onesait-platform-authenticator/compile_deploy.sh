: Copy the result target to devops image folder

dockerContainer="zeppelin"

mvn clean package -DskipTests

version=$(mvn help:evaluate -Dexpression=project.version -q -DforceStdout)

cp -a ./target/onesait-platform-authenticator-$version.jar ../../../devops/build-deploy/docker/dockerfiles/zeppelin-py3/onesait-platform-authenticator-$version.jar

echo "Copied authenticator version: $version to devops folder zeppelin-py3 "

echo ---- Moving package to docker container and decompressing ---- 
docker exec -u root -it $dockerContainer sh -c "rm /zeppelin/lib/onesait-platform-authenticator*.jar"
echo ---- Copy to container ---- 
docker cp ./target/onesait-platform-authenticator-$version.jar $dockerContainer:/zeppelin/lib/onesait-platform-authenticator-$version.jar
echo ---- Restarting container ---- 
docker restart $dockerContainer
echo ---- Finished operations ----  