// Jenkins pipeline for the API automation framework.
// Choose the environment and which tests to run when you click "Build with Parameters".
//
// Jenkins needs: a JDK 17 and Maven 3.9 tool configured with the names below,
// the "HTML Publisher" plugin (for the Serenity report) and the "JUnit" plugin.

pipeline {
    agent any

    tools {
        jdk   'JDK-21'      // name of the JDK tool in Manage Jenkins > Tools
        maven 'Maven-3.9'   // name of the Maven tool in Manage Jenkins > Tools
    }

    parameters {
        choice(name: 'ENVIRONMENT',
               choices: ['sit', 'uat', 'preprod'],
               description: 'Environment to test. Picks src/test/resources/config/<env>.properties')
        choice(name: 'TEST_SUITE',
               choices: ['smoke', 'regression', 'posts', 'negative', 'auth', 'custom'],
               description: 'Which tests to run (mapped to Cucumber tags below)')
        string(name: 'CUSTOM_TAGS',
               defaultValue: '',
               description: 'Only used when TEST_SUITE is "custom", e.g. @posts and not @negative')
        booleanParam(name: 'USE_API_CREDENTIALS',
                     defaultValue: false,
                     description: 'Tick when the environment has auth.enabled=true. Uses Jenkins credentials api-client-id and api-client-secret')
    }

    options {
        timestamps()
        timeout(time: 60, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    triggers {
        // Nightly run on weekdays (uses the default parameter values unless changed)
        cron('H 2 * * 1-5')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Run API tests') {
            steps {
                script {
                    def tagMap = [
                        smoke     : '@smoke',
                        regression: '@regression',
                        posts     : '@posts',
                        negative  : '@negative',
                        auth      : '@auth',
                        custom    : params.CUSTOM_TAGS
                    ]
                    def tags = tagMap[params.TEST_SUITE]
                    if (!tags?.trim()) {
                        error 'TEST_SUITE is "custom" but CUSTOM_TAGS is empty'
                    }

                    currentBuild.description = "${params.ENVIRONMENT} | ${tags}"
                    echo "Running ${tags} against ${params.ENVIRONMENT}"

                    // maven.test.failure.ignore=true lets the report be produced; failed tests mark the build UNSTABLE
                    def mvnCmd = "mvn -B clean verify -Denv=${params.ENVIRONMENT} \"-Dcucumber.filter.tags=${tags}\" -Dmaven.test.failure.ignore=true"

                    if (params.USE_API_CREDENTIALS) {
                        withCredentials([
                            string(credentialsId: 'api-client-id',     variable: 'API_CLIENT_ID'),
                            string(credentialsId: 'api-client-secret', variable: 'API_CLIENT_SECRET')
                        ]) {
                            bat mvnCmd
                        }
                    } else {
                        bat mvnCmd
                    }
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/failsafe-reports/*.xml'
            publishHTML(target: [
                reportName           : 'Serenity Report',
                reportDir            : 'target/site/serenity',
                reportFiles          : 'index.html',
                keepAll              : true,
                alwaysLinkToLastBuild: true,
                allowMissing         : true
            ])
            archiveArtifacts artifacts: 'target/site/serenity/**', allowEmptyArchive: true
        }
        unstable {
            echo 'Some tests failed. Open the Serenity Report for details.'
        }
        failure {
            echo 'The pipeline failed (build or configuration error). Check the console log.'
        }
    }
}
