/*
 * BaselTrack Stage-only CI/CD pipeline.
 * Stage deployment uses the existing Jenkins agent and credentials.
 */
pipeline {
    agent { label 'stage-environment' }

    parameters {
        booleanParam(
            name: 'DEPLOY_TO_STAGE',
            defaultValue: false,
            description: 'Request approval to deploy the verified images to Stage'
        )
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    environment {
        REGISTRY_HOST = '10.23.242.77:5000'
        REGISTRY_TLS_VERIFY = 'true'
        STAGE_DEPLOY_ATTEMPTED = 'false'
    }

    stages {
        stage('1. Checkout source') {
            steps {
                checkout scm
                bat 'git rev-parse HEAD'
            }
        }

        stage('2. Maven build and tests') {
            steps {
                bat 'mvn -version | findstr /C:"Java version: 17."'
                bat 'mvn -B clean test'
            }
        }

        stage('3. Coverage report and quality validation') {
            steps {
                bat 'mvn -B org.jacoco:jacoco-maven-plugin:0.8.13:report'
                bat 'powershell -NoProfile -ExecutionPolicy Bypass -File baseltrack.ps1 -Action CheckCoverage -MinimumLine 95 -MinimumBranch 90'
                archiveArtifacts allowEmptyArchive: true, artifacts: '**/target/site/jacoco/**'
            }
        }

        stage('4. Package and verify JARs') {
            steps {
                bat 'mvn -B -DskipTests package'
                bat 'powershell -NoProfile -ExecutionPolicy Bypass -File baseltrack.ps1 -Action VerifyJars'
                archiveArtifacts allowEmptyArchive: false, artifacts: '**/target/*.jar'
            }
        }

        stage('5. Fetch Stage environment and validate') {
            steps {
                withCredentials([file(credentialsId: 'baseltrack-stage-env', variable: 'ENV_FILE')]) {
                    bat 'powershell -NoProfile -ExecutionPolicy Bypass -File baseltrack.ps1 -Action Preflight -Environment Stage -EnvFilePath "%ENV_FILE%"'
                }
            }
        }

        stage('6. Build or reuse images') {
            steps {
                withCredentials([
                    file(credentialsId: 'baseltrack-stage-env', variable: 'ENV_FILE'),
                    usernamePassword(
                        credentialsId: 'container_registry',
                        usernameVariable: 'REGISTRY_USER',
                        passwordVariable: 'REGISTRY_PASSWORD'
                    )
                ]) {
                    bat 'powershell -NoProfile -ExecutionPolicy Bypass -File baseltrack.ps1 -Action Build -Environment Stage -EnvFilePath "%ENV_FILE%"'
                }
            }
        }

        stage('7. Push required images') {
            steps {
                withCredentials([
                    file(credentialsId: 'baseltrack-stage-env', variable: 'ENV_FILE'),
                    usernamePassword(
                        credentialsId: 'container_registry',
                        usernameVariable: 'REGISTRY_USER',
                        passwordVariable: 'REGISTRY_PASSWORD'
                    )
                ]) {
                    bat 'powershell -NoProfile -ExecutionPolicy Bypass -File baseltrack.ps1 -Action PublishImages -Environment Stage -EnvFilePath "%ENV_FILE%"'
                }
            }
        }

        stage('8. Request Stage approval') {
            when { expression { params.DEPLOY_TO_STAGE } }
            steps {
                input message: 'Deploy the verified BaselTrack images to Stage?', ok: 'Deploy to Stage'
            }
        }

        stage('9. Deploy to Stage') {
            when { expression { params.DEPLOY_TO_STAGE } }
            steps {
                script { env.STAGE_DEPLOY_ATTEMPTED = 'true' }
                withCredentials([file(credentialsId: 'baseltrack-stage-env', variable: 'ENV_FILE')]) {
                    bat 'powershell -NoProfile -ExecutionPolicy Bypass -File baseltrack.ps1 -Action Deploy -Environment Stage -EnvFilePath "%ENV_FILE%"'
                }
            }
        }

        stage('10. Smoke testing') {
            when { expression { params.DEPLOY_TO_STAGE } }
            steps {
                withCredentials([file(credentialsId: 'baseltrack-stage-env', variable: 'ENV_FILE')]) {
                    bat 'powershell -NoProfile -ExecutionPolicy Bypass -File baseltrack.ps1 -Action SmokeTest -Environment Stage -EnvFilePath "%ENV_FILE%"'
                }
            }
        }

        stage('11. Deployment verification') {
            when { expression { params.DEPLOY_TO_STAGE } }
            steps {
                withCredentials([file(credentialsId: 'baseltrack-stage-env', variable: 'ENV_FILE')]) {
                    bat 'powershell -NoProfile -ExecutionPolicy Bypass -File baseltrack.ps1 -Action Verify -Environment Stage -EnvFilePath "%ENV_FILE%"'
                }
            }
        }

        stage('12. Failure diagnostics and final summary') {
            steps {
                echo 'Build and deployment stages completed; failure diagnostics run automatically when Stage deployment fails.'
            }
        }
    }

    post {
        always {
            bat(returnStatus: true, script: 'podman logout %REGISTRY_HOST% >NUL 2>&1')
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
            junit allowEmptyResults: true, testResults: '**/target/failsafe-reports/*.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: '**/target/site/jacoco/**, **/target/*.jar'
        }
        success {
            echo 'BASELTRACK CI PIPELINE SUCCEEDED.'
        }
        failure {
            echo 'BASELTRACK PIPELINE FAILED. Review the failing stage and following diagnostics.'
            script {
                if (env.STAGE_DEPLOY_ATTEMPTED == 'true') {
                    withCredentials([file(credentialsId: 'baseltrack-stage-env', variable: 'ENV_FILE')]) {
                        bat(returnStatus: true, script: 'powershell -NoProfile -ExecutionPolicy Bypass -File baseltrack.ps1 -Action Diagnostics -Environment Stage -EnvFilePath "%ENV_FILE%"')
                    }
                }
            }
        }
    }
}
