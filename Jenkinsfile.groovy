



pipeline {
    agent any
    stages {
        stage('build') {
            steps {
                sh '''
                aws ecr get-login-password --region ap-southeast-1 | docker login --username AWS --password-stdin 845447182913.dkr.ecr.ap-southeast-1.amazonaws.com
                docker build -t kubernetes-project .
                docker tag kubernetes-project:latest 845447182913.dkr.ecr.ap-southeast-1.amazonaws.com/kubernetes-project:${BUILD_NUMBER}
                docker push 845447182913.dkr.ecr.ap-southeast-1.amazonaws.com/kubernetes-project:${BUILD_NUMBER}
                   '''
            }
        }
        stage('deploy') {
            steps {
                sh '''
                 sed "s/tag/${BUILD_NUMBER}/g" deployment-t.yaml > deployment-t-new.yaml
                 kubectl apply -f deployment-t-new.yaml
                 kubectl apply -f service-t.yaml
                '''
            }
        }
    }
}