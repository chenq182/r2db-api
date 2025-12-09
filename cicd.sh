#!/bin/bash -x

export REPO=10.23.0.3:5000 # docker.xinshucredit.com/k8s-app # 106.75.249.181:5000
export REPO_USER=test
export REPO_PASS=1234
export IMAGE=r2db-api
export TAG=0.0.1
export CHART=r2db-api
export VERSION=0.0.1
export NAME_SPACE=test

###### CI

if [[ $1 == "-d" ]]; then
  curl -u "${REPO_USER}:${REPO_PASS}" -s -I -X DELETE http://${REPO}/v2/app-charts/${CHART}/manifests/${VERSION}
  curl -u "${REPO_USER}:${REPO_PASS}" -s -I -X DELETE http://${REPO}/v2/${IMAGE}/manifests/${TAG}
  exit 0
fi

curl -u "${REPO_USER}:${REPO_PASS}" -s http://${REPO}/v2/${IMAGE}/manifests/${TAG} |grep -q MANIFEST_UNKNOWN
if [[ $? -eq 0 ]]; then
  # maven package
  docker login -u ${REPO_USER} -p ${REPO_PASS} ${REPO}
  docker build -t ${REPO}/${IMAGE}:${TAG} .
  docker push ${REPO}/${IMAGE}:${TAG}
  docker rmi ${REPO}/${IMAGE}:${TAG}
  docker logout ${REPO}
fi

curl -u "${REPO_USER}:${REPO_PASS}" -H "Accept: application/vnd.oci.image.manifest.v1+json" \
  -s http://${REPO}/v2/app-charts/${CHART}/manifests/${VERSION} |grep -q MANIFEST_UNKNOWN
if [[ $? -eq 0 ]]; then
  tar zcvf ${CHART}-${VERSION}.tgz helm/
  echo "${REPO_PASS}" |helm registry login ${REPO} -u ${REPO_USER} --password-stdin
  helm push ${CHART}-${VERSION}.tgz oci://${REPO}/app-charts
  helm registry logout ${REPO}
  rm -f ${CHART}-${VERSION}.tgz
fi

###### CD

if [[ $1 == "-u" ]]; then
  helm uninstall ${CHART} -n ${NAME_SPACE}
  exit 0
fi

kubectl get ns ${NAME_SPACE}
if [[ $? -ne 0 ]]; then
  kubectl create ns ${NAME_SPACE}
fi

kubectl get secret regcred -n ${NAME_SPACE}
if [[ $? -ne 0 ]]; then
  kubectl create secret docker-registry regcred --docker-server=${REPO} --docker-username=${REPO_USER} --docker-password=${REPO_PASS} -n ${NAME_SPACE}
fi

helm status ${CHART} -n ${NAME_SPACE}
if [[ $? -ne 0 ]]; then
  helm install ${CHART} oci://${REPO}/app-charts/${CHART} --version ${VERSION} \
    --username ${REPO_USER} --password ${REPO_PASS} -n ${NAME_SPACE}
fi
