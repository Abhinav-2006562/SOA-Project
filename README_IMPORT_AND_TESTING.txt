PROJECT REV - COMPLETE SPRING TOOLS SUITE IMPORT BUNDLE
========================================================

This ZIP contains all five original Maven/Spring Boot projects, with the
additional JUnit 5 testing classes merged into their respective src/test/java
folders.

PROJECTS
--------
project_rev_user
project_rev_product
project_rev_order
project_rev_eureka
project_rev_apigateway

IMPORT INTO SPRING TOOLS SUITE (STS)
------------------------------------
1. Extract this ZIP to a new folder.
2. In STS choose File -> Import -> Maven -> Existing Maven Projects.
3. Set Root Directory to the extracted folder that contains the five
   project_rev_* folders.
4. STS should detect all five pom.xml files. Select all five and click Finish.
5. Wait for Maven dependencies to download.
6. Right-click each project -> Maven -> Update Project.
7. Run each project separately using Run As -> Maven test.

TESTING CONTENT
---------------
User Service:
- User_ControllerUnitTest
- User_ControllerMvcIntegrationTest

Product Service:
- ProductControllerUnitTest
- ProductControllerMvcIntegrationTest

Order Service:
- OrderControllerUnitTest
- OrderControllerMvcIntegrationTest

API Gateway:
- JwtGatewayFilterUnitTest

Eureka:
- EurekaServerConfigurationTest

IMPORTANT NOTES
---------------
- Original production Java source files are retained.
- Existing application context test files are retained.
- Product and Order POMs include spring-boot-starter-test in test scope so
  JUnit 5, Mockito, and Spring test APIs used by the added tests are available.
- The MVC integration tests use MockMvc standalone setup and Mockito mocks.
  They verify HTTP routing, JSON binding, controller responses, and controller
  behavior, but do not start PostgreSQL or call live microservices.
- This is not a full live end-to-end test of all microservices together.
- Use JDK 17, matching the Java version declared in the supplied projects.
- Maven dependency resolution requires an internet connection on first build.

RUN COMMAND
-----------
From each project directory:
    mvn test

Or use the Maven wrapper supplied in each project:
    mvnw.cmd test

If STS shows stale build errors after import:
    Right-click project -> Maven -> Update Project
    Then Project -> Clean.
