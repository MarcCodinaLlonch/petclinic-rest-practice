pipeline {
    agent any

    options {
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
    }

    environment {
        FRONT_REPO = 'https://github.com/MarcCodinaLlonch/spring-petclinic-angular.git'
        BACKEND_URL = 'http://localhost:9966/petclinic/api'
        GEMINI_MODEL = 'gemini-flash-lite-latest'
        SEC_DIR = 'src/main/java/org/springframework/samples/petclinic'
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

        stage('AI Impact Analysis') {
            steps {
                // Si l'agent falla (p. ex. 503 de Google) no es trenca el pipeline: queda en UNSTABLE
                catchError(buildResult: 'SUCCESS', stageResult: 'UNSTABLE') {
                    withCredentials([string(credentialsId: 'gemini-api-key', variable: 'GEMINI_API_KEY')]) {
                        sh '''
                            mkdir -p reports ai-work
                            {
                                cat docs/impact-analysis-prompt.md

                                echo; echo "## FITXERS DEL PROJECTE"
                                git ls-files | grep -E "\\.(java|xml|properties|json|ts)$" | grep -v "^postman/" | head -150

                                echo; echo "## DIFF DELS ULTIMS COMMITS"
                                git diff HEAD~3 -- . ':!pom.xml' | head -300

                                echo; echo "## CODI DE SEGURETAT"
                                for f in $SEC_DIR/security/*.java; do
                                    echo "### $f"; cat "$f"
                                done

                                echo; echo "## US DE @CrossOrigin (fitxers)"
                                grep -rn "@CrossOrigin" $SEC_DIR | head -20

                                echo; echo "## SQL/HQL CONCATENAT (linies)"
                                grep -rn 'createQuery("[^"]*" *+' $SEC_DIR | head -20

                                echo; echo "## DECISIONS DE SONARQUBE SOBRE ISSUES"
                                echo "- 8 CORS (@CrossOrigin): False Positive, necessari perque el frontend (4200) consumeix el backend (9966)."
                                echo "- 2 CSRF desactivat i 1 PasswordEncoder: justificats (API stateless amb HTTP Basic; l'encoder ja es BCrypt)."
                                echo "- 7 'Use the return value of merge()': acceptats, canviar-ho altera el comportament."
                                echo "- 17 SQL dinamic (Medium) pendents: l'id es un Integer, risc practic baix."
                            } > ai-work/input.md

                            cd ai-work
                            export GEMINI_CLI_TRUST_WORKSPACE=true
                            OK=0
                            for i in 1 2 3; do
                                if gemini -m "$GEMINI_MODEL" -p "Segueix les instruccions del text d'entrada." < input.md > ../reports/impact-analysis.md 2> gemini-error.log \
                                   && [ -s ../reports/impact-analysis.md ]; then
                                    OK=1; break
                                fi
                                echo "Intent $i fallit, reintentant..."; sleep 20
                            done
                            cd ..
                            if [ "$OK" != "1" ]; then
                                echo "L'agent IA no ha respost (veure ai-work/gemini-error.log)"
                                exit 1
                            fi
                            echo "Analisi generada: $(wc -l < reports/impact-analysis.md) linies"
                        '''
                    }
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
            archiveArtifacts artifacts: 'target/site/jacoco/**, reports/**, backend.log, ai-work/gemini-error.log, frontend/playwright-report/**', allowEmptyArchive: true
            publishHTML(target: [reportDir: 'reports', reportFiles: 'newman-report.html',
                reportName: 'Newman Report', keepAll: true, allowMissing: true, alwaysLinkToLastBuild: true])
        }
        success { echo 'Pipeline correcte' }
        failure { echo 'Pipeline fallit: mira l\'stage que ha petat' }
    }
}
