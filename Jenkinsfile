pipeline {
    agent any

    tools {
        jdk 'JDK25'
        maven 'Maven-3.10.2'
    }

    environment {
        DOCKER_REPO = 'avikshanb/simple-calculator'
    }

    stages {

        stage('SCM Synchronization') {
            steps {
                echo 'Fetching source code from GitHub'
                checkout scm
            }
        }

        stage('Static Verification') {
            steps {
                echo 'Validating Maven project'
                bat 'mvn validate'
            }
        }

        stage('Compilation & Automated Testing') {
            steps {
                echo 'Compiling and executing JUnit tests'
                bat 'mvn clean package'
            }

            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                echo 'Starting SonarQube analysis'

                withSonarQubeEnv('SonarQube-Aviksha') {
                    bat 'mvn sonar:sonar'
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate(
                        abortPipeline: true,
                        webhookSecretId: 'sonarqube-webhook-secret-new'
                    )
                }
            }
        }

        stage('Docker Image Build') {
            steps {
                echo 'Building Docker Image...'

                bat 'docker build -t %DOCKER_REPO%:%BUILD_NUMBER% .'
            }
        }

        stage('Docker Image Tag') {
            steps {
                echo 'Tagging Docker Image...'

                bat 'docker tag %DOCKER_REPO%:%BUILD_NUMBER% %DOCKER_REPO%:latest'
            }
        }

        stage('Push to Docker Hub') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {

                    bat '''
                        @echo off

                        echo Logging in to Docker Hub...

                        powershell.exe -NoLogo -NoProfile -NonInteractive -Command "$env:DOCKER_PASSWORD | docker login --username $env:DOCKER_USERNAME --password-stdin; exit $LASTEXITCODE"

                        if errorlevel 1 exit /b 1

                        echo Pushing build-number image...

                        docker push %DOCKER_REPO%:%BUILD_NUMBER%

                        if errorlevel 1 (
                            docker logout
                            exit /b 1
                        )

                        echo Pushing latest image...

                        docker push %DOCKER_REPO%:latest

                        if errorlevel 1 (
                            docker logout
                            exit /b 1
                        )

                        echo Both images pushed successfully!

                        docker logout

                        exit /b 0
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'Build, Testing, Quality Gate and Docker Push Successful!'
        }

        failure {
            echo 'Pipeline failed. Check Console Output.'
        }
    }
}