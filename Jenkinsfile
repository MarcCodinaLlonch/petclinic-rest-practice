pipeline {
    agent any

    options {
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
    }

    environment {
        FRONT_REPO = 'https://github.com/MarcCodinaLlonch/spring-petclinic-angular.git'
        BACKEND_URL = 'http://localhost:9966/petclinic/api'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
                dir('frontend') {
                    git url: env.FRONT_REPO, branch: 'master'
                }
            }
        }

        stage('Build + Unit Tests + JaCoCo') {
            steps {
                sh 'mvn -B clean verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube Scan') {
            steps {
                withSonarQubeEnv('MySonar') {
                    sh '''mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                        -Dsonar.projectKey=petclinic-backend \
                        -Dsonar.projectName=petclinic-backend \
                        -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml'''
                }
            }
        }

        stage('Quality Gate') {
            steps {
                // Bloquejant: si el gate falla, el pipeline s'atura aqui
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Start Backend') {
            steps {
                sh '''
                    JAR=$(ls target/spring-petclinic-rest-*.jar | grep -v original | head -1)
                    echo "Arrencant $JAR"
                    JENKINS_NODE_COOKIE=dontKillMe nohup java -jar "$JAR" > backend.log 2>&1 &
                    echo $! > backend.pid
                '''
            }
        }

        stage('Health Check') {
            steps {
                // Reintents fins que l'endpoint respongui (sense sleep fix)
                sh '''
                    for i in $(seq 1 40); do
                        CODE=$(curl -s -o /dev/null -w "%{http_code}" ${BACKEND_URL}/pettypes || true)
                        if [ "$CODE" = "200" ]; then
                            echo "Backend disponible (intent $i)"
                            exit 0
                        fi
                        echo "Esperant backend... ($i/40, codi $CODE)"
                        sleep 3
                    done
                    echo "El backend no ha arrencat"
                    tail -50 backend.log
                    exit 1
                '''
            }
        }

        stage('API Tests (Newman)') {
            steps {
                sh '''
                    mkdir -p reports
                    newman run postman/PetClinic.postman_collection.json \
                        -e postman/Jenkins.postman_environment.json \
                        -r cli,htmlextra \
                        --reporter-htmlextra-export reports/newman-report.html
                '''
            }
        }

        stage('Frontend + Playwright E2E') {
            steps {
                dir('frontend') {
                    sh '''
                        npm ci --legacy-peer-deps
                        npx playwright install chromium
                        npx playwright test
                    '''
                }
            }
        }
    }

    post {
        always {
            sh '''
                if [ -f backend.pid ]; then kill $(cat backend.pid) 2>/dev/null || true; fi
                pkill -f "spring-petclinic-rest-.*jar" 2>/dev/null || true
                pkill -f "ng serve" 2>/dev/null || true
            '''
            archiveArtifacts artifacts: 'target/site/jacoco/**, reports/**, backend.log, frontend/playwright-report/**', allowEmptyArchive: true
            publishHTML(target: [reportDir: 'reports', reportFiles: 'newman-report.html',
                reportName: 'Newman Report', keepAll: true, allowMissing: true, alwaysLinkToLastBuild: true])
        }
        success { echo 'Pipeline correcte' }
        failure { echo 'Pipeline fallit: mira l\'stage que ha petat' }
    }
}
