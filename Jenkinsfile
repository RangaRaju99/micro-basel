/*
 * BaselTrack STAGE CI/CD pipeline.
 *
 * Agent: Windows Jenkins node labelled "stage-environment".
 * Required Jenkins credentials:
 *   - container_registry       : Username with password (private registry)
 *   - baseltrack-stage-env : Secret file containing stage .env properties
 *
 * Gitea webhook trigger is configured in the Jenkins job (Gitea plugin).
 * See GITEA-WEBHOOK.md. This avoids depending on an unverified trigger DSL method.
 */
pipeline {
    agent { label 'stage-environment' }

    parameters {
        booleanParam(name: 'ENABLE_CONTAINER_BUILD', defaultValue: false, description: 'Build Stage images')
        booleanParam(name: 'ENABLE_IMAGE_PUSH', defaultValue: false, description: 'Publish images to the Stage registry')
        booleanParam(name: 'ENABLE_STAGE_DEPLOY', defaultValue: false, description: 'Deploy the selected images to Stage')
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    environment {
        REGISTRY_HOST = '10.23.242.77:5000'
        REGISTRY_TLS_VERIFY = 'true'
    }

    stages {
        stage('1. Checkout') {
            steps {
                echo 'Checkout the exact Gitea revision that triggered this build.'
                checkout scm
                bat 'git rev-parse HEAD'
                bat 'git status --short'
            }
        }

        stage('2. Set immutable image tag') {
            steps {
                script {
                    env.IMAGE_TAG = "stage-${env.BUILD_NUMBER}"
                }
                echo "All nine images will use tag: ${env.IMAGE_TAG}"
            }
        }

        stage('3. Maven validation') {
            steps {
                bat 'mvn -B validate'
            }
        }

        stage('4. Maven compile (no tests)') {
            steps {
                bat 'mvn -B -DskipTests compile'
            }
        }

        stage('5. Package executable JARs (tests intentionally skipped here)') {
            steps {
                bat 'mvn -B -Dmaven.test.skip=true clean package'
                bat 'powershell -NoProfile -ExecutionPolicy Bypass -File scripts\\verify-jars.ps1'
                archiveArtifacts allowEmptyArchive: false, artifacts: '**/target/*.jar'
            }
        }

        stage('6. Unit tests') {
            steps {
                // This is the separate test stage requested. It executes Surefire tests.
                bat 'mvn -B test'
            }
        }

        stage('7. JaCoCo coverage gate') {
            steps {
                bat 'mvn -B org.jacoco:jacoco-maven-plugin:0.8.13:report'
                bat 'powershell -NoProfile -ExecutionPolicy Bypass -File scripts\\check-coverage.ps1 -MinimumLine 95 -MinimumBranch 90'
                archiveArtifacts allowEmptyArchive: true, artifacts: '**/target/site/jacoco/**'
            }
        }

        stage('8. Build nine separate Podman images') {
            when { expression { params.ENABLE_CONTAINER_BUILD } }
            steps {
                bat 'powershell -NoProfile -ExecutionPolicy Bypass -File scripts\\build-images.ps1'
                bat 'podman images --format "table {{.Repository}}:{{.Tag}} {{.ID}} {{.Size}}"'
            }
        }

        stage('9. Authenticate, push, pull and verify registry images') {
            when {
                expression {
                    params.ENABLE_CONTAINER_BUILD && params.ENABLE_IMAGE_PUSH
                }
            }
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'container_registry',
                    usernameVariable: 'REGISTRY_USER',
                    passwordVariable: 'REGISTRY_PASSWORD'
                )]) {
                    bat 'powershell -NoProfile -ExecutionPolicy Bypass -File scripts\\registry-publish-verify.ps1'
                }
            }
        }

        stage('10. Deploy to STAGE') {
            when {
                expression {
                    params.ENABLE_CONTAINER_BUILD &&
                        params.ENABLE_IMAGE_PUSH &&
                        params.ENABLE_STAGE_DEPLOY
                }
            }
            steps {
                input message: "Deploy image ${env.IMAGE_TAG} to STAGE?", ok: 'Deploy to STAGE'
                withCredentials([file(
                    credentialsId: 'baseltrack-stage-env',
                    variable: 'ENV_FILE'
                )]) {
                    bat 'powershell -NoProfile -ExecutionPolicy Bypass -File scripts\\deploy-stage.ps1 -EnvFilePath "%ENV_FILE%"'
                }
            }
        }

        stage('11. Stage verification and evidence') {
            when {
                expression {
                    params.ENABLE_CONTAINER_BUILD &&
                        params.ENABLE_IMAGE_PUSH &&
                        params.ENABLE_STAGE_DEPLOY
                }
            }
            steps {
                bat 'powershell -NoProfile -ExecutionPolicy Bypass -File scripts\\verify-stage.ps1'
                bat 'podman ps -a --format "table {{.Names}} {{.Image}} {{.Status}} {{.Ports}}"'
                bat 'podman images --format "table {{.Repository}}:{{.Tag}} {{.ID}} {{.Size}}"'
                bat 'podman network ls'
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
            junit allowEmptyResults: true, testResults: '**/target/failsafe-reports/*.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: '**/target/site/jacoco/**, **/target/*.jar'
        }
        success {
            echo "BASELTRACK CI PIPELINE SUCCEEDED. Image tag: ${env.IMAGE_TAG}"
            echo 'Image build, registry publish and Stage deployment require explicit parameters.'
        }
        failure {
            echo 'BASELTRACK PIPELINE FAILED. Read the first failing stage and its command output.'
        }
    }
}
