pipeline {
    agent any

    tools {
        jdk 'JDK25'
        maven 'Maven-3.10.2'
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
                echo 'Checking SonarQube Quality Gate'

                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate(
                        abortPipeline: true,
                        webhookSecretId: 'sonarqube-webhook-secret-new'
                    )
                }
            }
        }
    }

    post {
        success {
            echo 'Build, testing and Quality Gate passed!'
        }

        failure {
            echo 'Pipeline failed. Check Console Output.'
        }
    }
}