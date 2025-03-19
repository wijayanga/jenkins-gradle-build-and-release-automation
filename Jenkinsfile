def publishToFolder(){
   def properties = readProperties file: './build.properties'
   def version = properties.version
   def build_number = "${env.BUILD_NUMBER}"
   def jarLib_package_name = "JarLite-${version}"
   def release_path = "${version}/${build_number}"

   env.JARLIB_PACKAGE_NAME = jarLib_package_name
   env.RELEASE_PATH = release_path

   if (env.BRANCH_NAME.contains('release/') || env.BRANCH_NAME.contains('hotfix/') || env.BRANCH_NAME == 'master') {
       env.REPOSITORY_ROOT = "${env.SDRIVE}/build/release_candidate"
       env.PUBLISH_SC_DIR = "${env.REPOSITORY_ROOT}/SkyDRM/JarLite/${env.RELEASE_PATH}"
   }

   echo "Publishing to: ${env.PUBLISH_SC_DIR}"

   // Remove if existing and create new
   sh '''
      if [ -d "${PUBLISH_SC_DIR}" ]; then rm -Rf ${PUBLISH_SC_DIR}; fi
      mkdir -p ${PUBLISH_SC_DIR}

      # Copy built artifacts to the target directory
      cp -R build/distributions/*.zip ${PUBLISH_SC_DIR}/
      cp -R build/libs/*.map ${PUBLISH_SC_DIR}/

      # Copy the TaggingLibrary pkg to BODA
      #cp ./buildoutput/${JARLIB_PACKAGE_NAME} ${PUBLISH_SC_DIR}/
      #cp ./buildoutput/proguard.map ${PUBLISH_SC_DIR}/
   '''
}

pipeline {
    agent any

    environment {
        LIB_FOLDER = "${env.SDRIVE}/build/rmsbuild/"
        JDK_VERSION = "17.0.7"
        JDK_HOME = "${LIB_FOLDER}xlib/jdk-${JDK_VERSION}"
    }

    parameters {
        booleanParam(name: 'PUBLISH_TO_ARTIFACTORY', defaultValue: false, description: 'Publish to Artifactory?')
    }

    stages {
        stage('Setup'){
            steps {
                echo '################################################ Preparing Build Setup..##########################'
                echo 'Copying JDK-${JDK_VERSION}'
                sh 'mkdir -p ./xlib/jdk-${JDK_VERSION}'
                sh 'cp -R ${LIB_FOLDER}/xlib/jdk-${JDK_VERSION}/* ./xlib/jdk-${JDK_VERSION}'
                sh 'chmod +x ./gradlew' // Ensure the gradlew script is executable
            }
        }

        stage('Validate') {
            steps {
                echo '################################################ Running Validations..############################'
                sh './gradlew -Dorg.gradle.java.home=${JDK_HOME} clean check'
            }
        }

        stage('Build') {
            steps {
                echo '################################################ Building..#######################################'
                //sh './gradlew -Dorg.gradle.java.home=${JDK_HOME} clean build'
                sh './gradlew -Dorg.gradle.java.home=${JDK_HOME} clean publishZip -x check'
            }
        }
        
         stage('Test') {
            steps {
                echo '################################################ Testing..########################################'
                sh './gradlew  -Dorg.gradle.java.home=${JDK_HOME} test'
            }
        }

        stage('Sonarqube') {
                    steps {
                        echo '################################################ Running Sonarqube..######################'
                        sh './gradlew -Dorg.gradle.java.home=${JDK_HOME} jacocoTestReport'
                        sh './gradlew -Dorg.gradle.java.home=${JDK_HOME} sonarqube'
                    }
                }

        stage('Publish') {
            when {
                expression {
                    params.PUBLISH_TO_ARTIFACTORY == true
                }
            }

            steps {
                echo '################################################ Publishing to Artifactory..######################'
                sh './gradlew -Dorg.gradle.java.home=${JDK_HOME} artifactoryPublish'
            }
        }

       stage('Push Build') {
             steps {
                script {
                    publishToFolder()
                }
             }
       }
    }
}
