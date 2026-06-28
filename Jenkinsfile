pipeline {
    agent any

    environment {
        DOCKER_REGISTRY = 'your-docker-registry'
        IMAGE_TAG = "${env.BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }

        stage('Build Backend') {
            steps {
                dir('backend') { sh 'mvn clean package -DskipTests' }
            }
        }

        stage('Test Backend') {
            steps {
                dir('backend') { sh 'mvn test' }
            }
            post {
                always { junit 'backend/target/surefire-reports/*.xml' }
            }
        }

        stage('Build Frontend') {
            steps {
                dir('frontend') {
                    sh 'npm install'
                    sh 'npm run build'
                }
            }
        }

        stage('Docker Build & Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'docker-creds',
                        usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    sh "docker login -u $DOCKER_USER -p $DOCKER_PASS $DOCKER_REGISTRY"
                    sh "docker build -f Dockerfile.backend -t $DOCKER_REGISTRY/idverify-backend:${IMAGE_TAG} ."
                    sh "docker build -f Dockerfile.frontend -t $DOCKER_REGISTRY/idverify-frontend:${IMAGE_TAG} ."
                    sh "docker push $DOCKER_REGISTRY/idverify-backend:${IMAGE_TAG}"
                    sh "docker push $DOCKER_REGISTRY/idverify-frontend:${IMAGE_TAG}"
                }
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                withCredentials([file(credentialsId: 'kubeconfig', variable: 'KUBECONFIG')]) {
                    sh "kubectl apply -f k8s/"
                    sh "kubectl set image deployment/idverify-backend backend=$DOCKER_REGISTRY/idverify-backend:${IMAGE_TAG} -n idverify"
                    sh "kubectl set image deployment/idverify-frontend frontend=$DOCKER_REGISTRY/idverify-frontend:${IMAGE_TAG} -n idverify"
                    sh "kubectl rollout status deployment/idverify-backend -n idverify"
                    sh "kubectl rollout status deployment/idverify-frontend -n idverify"
                }
            }
        }
    }

    post {
        success { echo "Deployment ${env.BUILD_NUMBER} succeeded" }
        failure { echo "Build ${env.BUILD_NUMBER} failed" }
    }
}
