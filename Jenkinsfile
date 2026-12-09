// Pipeline de CotizaViaje. Se usa en DOS jobs de Jenkins (tipo Pipeline desde SCM), uno por ambiente:
//   cotiza-test : rama test  -> pruebas unitarias + integración, despliega https://erick-ss.duckdns.org/cotiza-test/
//   cotiza-prod : rama prod  -> pruebas unitarias, despliega https://erick-ss.duckdns.org/cotiza/
// Flujo de ramas: develop --PR--> test --PR--> prod.
//
// Credentials de Jenkins (ninguna clave vive en el repositorio):
//   cotiza-env-test / cotiza-env-prod : Secret file con las variables del ambiente (ver .env.test.example)
//   mysql-root-password               : Secret text con la clave root de shared-mysql
pipeline {
  agent any

  options {
    disableConcurrentBuilds()
    timestamps()
    timeout(time: 30, unit: 'MINUTES')
    buildDiscarder(logRotator(numToKeepStr: '10'))
  }

  triggers {
    githubPush() // webhook de GitHub: http://IP_EC2:8080/github-webhook/
    pollSCM('H/5 * * * *') // respaldo si el repo no tiene webhook: revisa la rama cada 5 minutos
  }

  environment {
    // El ambiente sale de la rama (multibranch) o, en un job normal, del nombre del job: cotiza-test o cotiza-prod.
    AMBIENTE = "${env.BRANCH_NAME ?: (env.JOB_NAME.endsWith('-prod') ? 'prod' : (env.JOB_NAME.endsWith('-test') ? 'test' : ''))}"
  }

  stages {
    stage('Validar ambiente') {
      steps {
        script {
          if (!(env.AMBIENTE in ['test', 'prod'])) {
            error "Este pipeline solo despliega test y prod (nombra el job cotiza-test o cotiza-prod; actual: '${env.AMBIENTE}')"
          }
        }
      }
    }

    stage('Pruebas unitarias backend') {
      steps {
        // La etapa "test" del Dockerfile ejecuta "mvn -B test" con H2; si falla una prueba, falla el build.
        sh 'docker build --target test ./service'
      }
    }

    stage('Pruebas frontend') {
      steps {
        // La etapa "test" del Dockerfile ejecuta vitest.
        sh 'docker build --target test ./client'
      }
    }

    stage('Preparar red y base de datos') {
      steps {
        withCredentials([
          file(credentialsId: "cotiza-env-${env.AMBIENTE}", variable: 'ENV_FILE'),
          string(credentialsId: 'mysql-root-password', variable: 'MYSQL_ROOT_PASSWORD')
        ]) {
          // Comillas simples: el shell lee las variables, así Groovy nunca imprime secretos.
          sh '''
            set -a; . "$ENV_FILE"; set +a
            [ "$STAGE" = "$AMBIENTE" ] || { echo "STAGE del Secret file ($STAGE) no coincide con el job ($AMBIENTE)"; exit 1; }
            sh scripts/preparar-red-y-bd.sh
          '''
        }
      }
    }

    stage('Desplegar') {
      steps {
        withCredentials([file(credentialsId: "cotiza-env-${env.AMBIENTE}", variable: 'ENV_FILE')]) {
          sh '''
            set -a; . "$ENV_FILE"; set +a
            [ "$STAGE" = "$AMBIENTE" ] || { echo "STAGE del Secret file ($STAGE) no coincide con el job ($AMBIENTE)"; exit 1; }
            docker compose -p cotiza-$AMBIENTE --env-file "$ENV_FILE" build
            docker compose -p cotiza-$AMBIENTE --env-file "$ENV_FILE" up -d --remove-orphans --wait --wait-timeout 180 \
            || { docker logs --tail 80 cotiza-$AMBIENTE-back; exit 1; }
          '''
        }
      }
    }

    stage('Pruebas de integración') {
      when { expression { env.AMBIENTE == 'test' } }
      steps {
        withCredentials([file(credentialsId: "cotiza-env-${env.AMBIENTE}", variable: 'ENV_FILE')]) {
          // Login real con la cookie de sesión y peticiones autenticadas, por la red interna del ambiente.
          sh '''
            set -a; . "$ENV_FILE"; set +a
            docker run --rm --network cotiza-$AMBIENTE-net \
              -e STAGE -e SUPERADMIN_USER -e SUPERADMIN_PASS -e OPERADOR_USER -e OPERADOR_PASS \
              -v "$WORKSPACE/scripts:/scripts:ro" \
              --entrypoint sh curlimages/curl:8.10.1 /scripts/prueba-integracion.sh \
            || { docker logs --tail 80 cotiza-$AMBIENTE-back; exit 1; }
          '''
        }
      }
    }

    stage('Smoke test por el proxy') {
      steps {
        withCredentials([file(credentialsId: "cotiza-env-${env.AMBIENTE}", variable: 'ENV_FILE')]) {
          // Entra por edge-proxy (HTTPS en el host), igual que un usuario. -k: el certificado es del dominio, no de 127.0.0.1.
          // /auth/me sin sesión responde 401: basta con que no sea 5xx (502/504 = el proxy no llega al backend).
          sh '''
            set -a; . "$ENV_FILE"; set +a
            curl -skf --retry 5 --retry-delay 3 --retry-all-errors -o /dev/null "https://127.0.0.1${PUBLIC_BASE}" \
            || { echo "Falló el frontend por el proxy. ¿Existe ~/infra/proxy/apps/cotiza.conf?"; exit 1; }
            codigo=$(curl -sk --retry 5 --retry-delay 3 -o /dev/null -w '%{http_code}' "https://127.0.0.1${PUBLIC_API}/auth/me")
            echo "GET ${PUBLIC_API}/auth/me -> $codigo"
            [ "$codigo" -ge 200 ] && [ "$codigo" -lt 500 ] \
            || { echo "Falló la API por el proxy"; docker logs --tail 80 cotiza-$AMBIENTE-back; exit 1; }
          '''
        }
      }
    }
  }

  post {
    always {
      // Limpia imágenes intermedias de las pruebas.
      sh 'docker image prune -f || true'
    }
    success { echo "Pipeline correcto en ${env.AMBIENTE}" }
    failure { echo "Pipeline fallido en ${env.AMBIENTE}" }
  }
}
