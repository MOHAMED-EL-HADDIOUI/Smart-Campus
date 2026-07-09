{{/*
Expand the name of the chart.
*/}}
{{- define "smartcampus.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Create a default fully qualified app name.
We truncate at 63 chars because some Kubernetes name fields are limited to this (by the DNS naming spec).
If release name contains chart name it will be used as a full name.
*/}}
{{- define "smartcampus.fullname" -}}
{{- if .Values.fullnameOverride }}
{{- .Values.fullnameOverride | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- $name := default .Chart.Name .Values.nameOverride }}
{{- if contains $name .Release.Name }}
{{- .Release.Name | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- printf "%s-%s" .Release.Name $name | trunc 63 | trimSuffix "-" }}
{{- end }}
{{- end }}
{{- end }}

{{/*
Create chart name and version as used by the chart label.
*/}}
{{- define "smartcampus.chart" -}}
{{- printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Common labels
*/}}
{{- define "smartcampus.labels" -}}
helm.sh/chart: {{ include "smartcampus.chart" . }}
{{ include "smartcampus.selectorLabels" . }}
{{- if .Chart.AppVersion }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
{{- end }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
{{- end }}

{{/*
Selector labels
*/}}
{{- define "smartcampus.selectorLabels" -}}
app.kubernetes.io/name: {{ include "smartcampus.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
{{- end }}

{{/*
Create the name of the service account to use
*/}}
{{- define "smartcampus.serviceAccountName" -}}
{{- if .Values.serviceAccount.create }}
{{- default (include "smartcampus.fullname" .) .Values.serviceAccount.name }}
{{- else }}
{{- default "default" .Values.serviceAccount.name }}
{{- end }}
{{- end }}

{{/*
Return the proper image name
*/}}
{{- define "smartcampus.image" -}}
{{- $registryName := .Values.global.imageRegistry -}}
{{- $repositoryName := .Values.image.repository -}}
{{- $separator := ":" -}}
{{- $tagName := .Values.image.tag | default .Chart.AppVersion -}}
{{- printf "%s/%s%s%s" $registryName $repositoryName $separator $tagName | trimPrefix "/" -}}
{{- end }}

{{/*
Return the proper image name for backend
*/}}
{{- define "smartcampus.backendImage" -}}
{{- $registryName := .Values.global.imageRegistry -}}
{{- $repositoryName := .Values.backend.image.repository -}}
{{- $separator := ":" -}}
{{- $tagName := .Values.backend.image.tag | default .Chart.AppVersion -}}
{{- printf "%s/%s%s%s" $registryName $repositoryName $separator $tagName | trimPrefix "/" -}}
{{- end }}

{{/*
Return the proper image name for frontend
*/}}
{{- define "smartcampus.frontendImage" -}}
{{- $registryName := .Values.global.imageRegistry -}}
{{- $repositoryName := .Values.frontend.image.repository -}}
{{- $separator := ":" -}}
{{- $tagName := .Values.frontend.image.tag | default .Chart.AppVersion -}}
{{- printf "%s/%s%s%s" $registryName $repositoryName $separator $tagName | trimPrefix "/" -}}
{{- end }}
