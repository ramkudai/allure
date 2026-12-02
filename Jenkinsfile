
pipeline {
    agent any

    tools {
        maven 'Maven'
        allure 'Allure'
    }

    parameters {
        choice(
            name: 'BROWSER',
            choices: ['chromium', 'firefox', 'webkit'],
            description: 'Select browser for UI tests'
        )
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Getting project from Git'
            }
        }

        stage('Check Tools') {
            steps {
                sh 'java -version'
                sh 'mvn -version'
            }
        }

        stage('Run UI Tests') {
            steps {
                echo "Selected browser: ${params.BROWSER}"

                sh "mvn -B clean test -Dbrowser=${params.BROWSER}"
            }
        }
    }

    post {
        always {
            allure([
                includeProperties: false,
                jdk: '',
                results: [[path: 'target/allure-results']]
            ])

            junit(
                testResults: 'target/surefire-reports/*.xml',
                allowEmptyResults: true
            )
        }
    }
}