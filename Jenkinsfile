pipeline {
    agent any

    options {
        timeout(time: 1, unit: 'HOURS')
        timestamps()
        ansiColor('xterm')
        disableConcurrentBuilds()
    }

    environment {
        GRADLE_OPTS = '-Dorg.gradle.daemon=false -Dorg.gradle.jvmargs="-Xmx2048m -XX:MaxMetaspaceSize=512m"'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Grant Permissions') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'chmod +x gradlew'
                    }
                }
            }
        }

        stage('Run Unit Tests') {
            steps {
                script {
                    if (isUnix()) {
                        sh './gradlew test --continue'
                    } else {
                        bat 'gradlew.bat test --continue'
                    }
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'app/build/test-results/**/*.xml'
                }
            }
        }

        stage('Build Debug APK') {
            steps {
                script {
                    if (isUnix()) {
                        sh './gradlew assembleDebug'
                    } else {
                        bat 'gradlew.bat assembleDebug'
                    }
                }
            }
        }

        stage('Archive Artifacts') {
            steps {
                archiveArtifacts artifacts: 'app/build/outputs/apk/**/*.apk', fingerprint: true, allowEmptyArchive: false
            }
        }
    }

    post {
        success {
            echo 'BingaTV CI Build completed successfully!'
        }
        failure {
            echo 'BingaTV CI Build failed. Please check the logs.'
        }
    }
}
