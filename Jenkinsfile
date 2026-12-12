pipeline {
    agent { label 'dev_environment' }

    parameters {
        booleanParam(name: 'ENABLE_CONTAINER_BUILD', defaultValue: false, description: 'Disabled: build Podman images')
        booleanParam(name: 'ENABLE_IMAGE_PUSH', defaultValue: false, description: 'Disabled: push Podman images')
        booleanParam(name: 'ENABLE_DEV_DEPLOY', defaultValue: false, description: 'Disabled: deploy to development')
        string(name: 'IMAGE_TAG', defaultValue: 'dev', description: 'Approved image tag')
        string(name: 'REGISTRY_URL', defaultValue: '', description: 'Approved container registry URL')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Load environment credentials') {
            steps {
                withCredentials([file(credentialsId: 'environment_variable', variable: 'ENV_FILE')]) {
                    bat 'powershell -NoProfile -ExecutionPolicy Bypass -File scripts/load-env.ps1 -EnvFile "%ENV_FILE%"'
                }
            }
        }

        stage('Maven verify') {
            steps {
                bat 'mvn -B clean verify'
            }
        }

        stage('JaCoCo coverage gate') {
            steps {
                bat 'powershell -NoProfile -ExecutionPolicy Bypass -File scripts/aggregate-jacoco.ps1 -Root . -MinimumLine 95 -MinimumBranch 90'
            }
        }

        stage('Package applications') {
            steps {
                bat 'mvn -B -DskipTests package'
                archiveArtifacts allowEmptyArchive: true, artifacts: '**/target/*.jar'
            }
        }

        stage('Podman image build') {
            when { expression { params.ENABLE_CONTAINER_BUILD == true } }
            steps {
                bat 'podman build -f eureka-server\\Dockerfile -t baseltrack/eureka-server:%IMAGE_TAG% .'
                bat 'podman build -f api-gateway\\Dockerfile -t baseltrack/api-gateway:%IMAGE_TAG% .'
                bat 'podman build -f identity-service\\Dockerfile -t baseltrack/identity-service:%IMAGE_TAG% .'
                bat 'podman build -f configuration-service\\Dockerfile -t baseltrack/configuration-service:%IMAGE_TAG% .'
                bat 'podman build -f ingestion-service\\Dockerfile -t baseltrack/ingestion-service:%IMAGE_TAG% .'
                bat 'podman build -f calculation-service\\Dockerfile -t baseltrack/calculation-service:%IMAGE_TAG% .'
                bat 'podman build -f reconciliation-service\\Dockerfile -t baseltrack/reconciliation-service:%IMAGE_TAG% .'
                bat 'podman build -f reporting-service\\Dockerfile -t baseltrack/reporting-service:%IMAGE_TAG% .'
                bat 'podman build -f notification-service\\Dockerfile -t baseltrack/notification-service:%IMAGE_TAG% .'
            }
        }

        stage('Registry push') {
            when { expression { params.ENABLE_IMAGE_PUSH == true && params.ENABLE_CONTAINER_BUILD == true } }
            steps {
                withCredentials([usernamePassword(credentialsId: 'container_registry', usernameVariable: 'REGISTRY_USER', passwordVariable: 'REGISTRY_PASSWORD')]) {
                    bat 'echo %REGISTRY_PASSWORD%| podman login --username %REGISTRY_USER% --password-stdin %REGISTRY_URL%'
                    bat 'podman push baseltrack/eureka-server:%IMAGE_TAG% %REGISTRY_URL%/baseltrack/eureka-server:%IMAGE_TAG%'
                    bat 'podman push baseltrack/api-gateway:%IMAGE_TAG% %REGISTRY_URL%/baseltrack/api-gateway:%IMAGE_TAG%'
                    bat 'podman push baseltrack/identity-service:%IMAGE_TAG% %REGISTRY_URL%/baseltrack/identity-service:%IMAGE_TAG%'
                    bat 'podman push baseltrack/configuration-service:%IMAGE_TAG% %REGISTRY_URL%/baseltrack/configuration-service:%IMAGE_TAG%'
                    bat 'podman push baseltrack/ingestion-service:%IMAGE_TAG% %REGISTRY_URL%/baseltrack/ingestion-service:%IMAGE_TAG%'
                    bat 'podman push baseltrack/calculation-service:%IMAGE_TAG% %REGISTRY_URL%/baseltrack/calculation-service:%IMAGE_TAG%'
                    bat 'podman push baseltrack/reconciliation-service:%IMAGE_TAG% %REGISTRY_URL%/baseltrack/reconciliation-service:%IMAGE_TAG%'
                    bat 'podman push baseltrack/reporting-service:%IMAGE_TAG% %REGISTRY_URL%/baseltrack/reporting-service:%IMAGE_TAG%'
                    bat 'podman push baseltrack/notification-service:%IMAGE_TAG% %REGISTRY_URL%/baseltrack/notification-service:%IMAGE_TAG%'
                }
            }
        }

        stage('Development deployment') {
            when { expression { params.ENABLE_DEV_DEPLOY == true && params.ENABLE_CONTAINER_BUILD == true } }
            steps {
                echo 'Deployment requires approved environment, database access and podman-compose configuration.'
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
            junit allowEmptyResults: true, testResults: '**/target/failsafe-reports/*.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: '**/target/site/jacoco/**, **/target/*.jar'
        }
        failure {
            echo 'Build, tests or coverage gate failed. Deployment stages were not considered successful.'
        }
        success {
            echo 'CI verification completed. Container and deployment stages require explicit approved parameters.'
        }
    }
}
