
pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
    }

    tools {
        allure 'Allure'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Getting source code from Git'
                checkout scm
            }
        }

        stage('Run UI Tests') {
            steps {
                echo 'Running Playwright tests'
                bat 'mvn -B clean test'
            }
        }
    }

    post {
        always {

            echo 'Publishing JUnit results'

            junit testResults: 'target/surefire-reports/*.xml',
                  allowEmptyResults: true

            echo 'Generating Allure report'

            allure([
                includeProperties: false,
                jdk: '',
                results: [[
                    path: 'target/allure-results'
                ]]
            ])

            archiveArtifacts(
                artifacts: 'target/surefire-reports/**, target/allure-results/**',
                allowEmptyArchive: true
            )
        }
    }
}