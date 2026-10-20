pipeline {
    agent any
    tools {
        maven 'Maven3'
    }
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Build Image') {
            steps {
                sh 'mvn -B clean package'
                docker build . -t my-image
            }
        }
        stage('Smoke Test') {
            steps {
                sh 'mvn -B test'
                sh docker run --rm my-image

                docker run --rm my-image

            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }
    }
}