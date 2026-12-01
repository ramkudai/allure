
pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
    }

    tools {
        maven 'Maven'
        allure 'Allure'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Getting source code from Git'
                checkout scm
            }
        }

        stage('Check Environment') {
            steps {
                sh 'java -version'
                sh 'mvn -version'
            }
        }

        stage('Run UI Tests') {
            steps {
                echo 'Running Playwright tests'
                sh 'mvn -B clean test'
            }
        }
    }

    post {
        always {

            junit testResults: 'target/surefire-reports/*.xml',
                  allowEmptyResults: true

            allure([
                includeProperties: false,
                jdk: '',
                results: [[path: 'target/allure-results']]
            ])

            archiveArtifacts(
                artifacts: 'target/surefire-reports/**, target/allure-results/**',
                allowEmptyArchive: true
            )
        }
    }
}
