pipeline {
    agent any
    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        timeout(time: 10, unit: 'MINUTES')
    }
    stages {
        stage('Checkout') {
            steps {
                // Prevent reports from an older build being published after a failure.
                deleteDir()
                checkout scm
            }
        }
        stage('Build') {
            steps {
                sh './gradlew --no-daemon --console=plain clean assemble'
            }
        }
        stage('Test and coverage') {
            steps {
                // The test finalizer generates coverage even when a test fails.
                sh './gradlew --no-daemon --console=plain build'
            }
        }
    }
    post {
        always {
            junit testResults: 'build/test-results/test/TEST-*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'build/reports/tests/test/**,build/reports/jacoco/test/**', allowEmptyArchive: true
        }
    }
}
