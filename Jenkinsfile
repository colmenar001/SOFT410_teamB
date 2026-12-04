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
                sh 'git rev-parse HEAD > tested-commit.txt'
            }
        }
        stage('Build') {
            steps {
                sh './gradlew --no-daemon --console=plain --version'
                sh './gradlew --no-daemon --console=plain clean assemble'
            }
        }
        stage('Test and coverage') {
            steps {
                // The test finalizer generates coverage even when a test fails.
                sh './gradlew --no-daemon --console=plain build'
                sh '''
                    test -s build/reports/tests/test/index.html
                    test -s build/reports/jacoco/test/html/index.html
                    test -s build/reports/jacoco/test/jacocoTestReport.xml
                '''
            }
        }
    }
    post {
        always {
            junit testResults: 'build/test-results/test/TEST-*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'tested-commit.txt,build/test-results/test/TEST-*.xml,build/reports/tests/test/**,build/reports/jacoco/test/**', allowEmptyArchive: true
        }
    }
}
