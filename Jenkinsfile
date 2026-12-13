pipeline {
    agent { label 'dev_environment' }

    parameters {
        choice(name: 'DEPLOY_ENV', choices: ['dev', 'stage'], description: 'Target environment when deployment is explicitly enabled')
        booleanParam(name: 'ENABLE_CONTAINER_BUILD', defaultValue: false, description: 'Build Podman images after verification')
        booleanParam(name: 'ENABLE_IMAGE_PUSH', defaultValue: false, description: 'Push verified Podman images')
        booleanParam(name: 'ENABLE_DEPLOY', defaultValue: false, description: 'Deploy to the selected environment')
        string(name: 'IMAGE_TAG', defaultValue: '', description: 'Optional tag override; defaults to <environment>-<build number>')
        string(name: 'REGISTRY_URL', defaultValue: '', description: 'Optional registry override; otherwise uses the selected environment settings')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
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

        stage('Archive executable applications') {
            steps {
                archiveArtifacts allowEmptyArchive: false, artifacts: 'eureka-server/target/eureka-server-1.0.0.jar,api-gateway/target/api-gateway-1.0.0.jar,identity-service/target/identity-service-1.0.0.jar,configuration-service/target/configuration-service-1.0.0.jar,ingestion-service/target/ingestion-service-1.0.0.jar,calculation-service/target/calculation-service-1.0.0.jar,reconciliation-service/target/reconciliation-service-1.0.0.jar,reporting-service/target/reporting-service-1.0.0.jar,notification-service/target/notification-service-1.0.0.jar'
            }
        }

        stage('Podman image build') {
            when { expression { params.ENABLE_CONTAINER_BUILD == true } }
            steps {
                bat 'powershell -NoProfile -ExecutionPolicy Bypass -File scripts\\podman-images.ps1 -Operation build'
            }
        }

        stage('Registry push') {
            when { expression { params.ENABLE_IMAGE_PUSH == true && params.ENABLE_CONTAINER_BUILD == true } }
            steps {
                withCredentials([usernamePassword(credentialsId: 'container_registry', usernameVariable: 'REGISTRY_USER', passwordVariable: 'REGISTRY_PASSWORD')]) {
                    bat 'powershell -NoProfile -ExecutionPolicy Bypass -File scripts\\podman-images.ps1 -Operation push'
                }
            }
        }

        stage('DEV deployment') {
            when {
                allOf {
                    expression { params.ENABLE_DEPLOY == true && params.ENABLE_CONTAINER_BUILD == true && params.ENABLE_IMAGE_PUSH == true }
                    expression { params.DEPLOY_ENV == 'dev' }
                }
            }
            steps {
                script {
                    withCredentials([file(credentialsId: 'environment_variable_dev', variable: 'ENV_FILE')]) {
                        bat 'powershell -NoProfile -ExecutionPolicy Bypass -File scripts\\deploy-podman.ps1 -Environment dev -Action up'
                    }
                }
            }
        }

        stage('STAGE deployment') {
            when {
                allOf {
                    expression { params.ENABLE_DEPLOY == true && params.ENABLE_CONTAINER_BUILD == true && params.ENABLE_IMAGE_PUSH == true }
                    expression { params.DEPLOY_ENV == 'stage' }
                }
            }
            steps {
                script {
                    withCredentials([file(credentialsId: 'environment_variable_stage', variable: 'ENV_FILE')]) {
                        bat 'powershell -NoProfile -ExecutionPolicy Bypass -File scripts\\deploy-podman.ps1 -Environment stage -Action up'
                    }
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
            junit allowEmptyResults: true, testResults: '**/target/failsafe-reports/*.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: '**/target/site/jacoco/**, eureka-server/target/eureka-server-1.0.0.jar,api-gateway/target/api-gateway-1.0.0.jar,identity-service/target/identity-service-1.0.0.jar,configuration-service/target/configuration-service-1.0.0.jar,ingestion-service/target/ingestion-service-1.0.0.jar,calculation-service/target/calculation-service-1.0.0.jar,reconciliation-service/target/reconciliation-service-1.0.0.jar,reporting-service/target/reporting-service-1.0.0.jar,notification-service/target/notification-service-1.0.0.jar'
        }
        failure {
            echo 'Build, tests or coverage gate failed. Deployment stages were not considered successful.'
        }
        success {
            echo 'CI verification completed. Container, push and deployment stages require explicit approved parameters.'
        }
    }
}
