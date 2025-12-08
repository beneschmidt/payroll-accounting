# Payroll Accounting System

This project is a payroll accounting system, but currently only manages employee time recordings. It supports creating
employee time recordings on a monthly basis through a secured REST API and also integrates an external
time recording system by recurringly importing time recordings through an external API.

# Features

This project currently provides two main features:

- public API to create time recordings on a monthly basis (
  see [TimesheetController.java](src/main/java/com/schmidt/benedikt/payroll_accounting/api/TimesheetController.java))
- Scheduler job to import time recordings from an external system (
  see [GoogleTimeRecordingsImportJob.java](src/main/java/com/schmidt/benedikt/payroll_accounting/scheduler/GoogleTimeRecordingsImportJob.java))

(these files are a good start to explore the rest of the application)

Additional important features were implemented to make these two features work:

- API Security with JWT Tokens by exposing a login and register API and by providing an internal user management
- data storage in postgresql with hibernate and jpa repositories
- a fake time recording platform API that is called from the Scheduler job (
  see [FakeGoogleTimeRecordingPlatform.java](src/main/java/com/schmidt/benedikt/payroll_accounting/fake_platform/api/FakeGoogleTimeRecordingPlatform.java))
    - hosted in the same application, but on a different endpoint (just to get it all up and running with one startup)
    - secured through API-Key access for communication without user interaction
    - exposes additional API to throw in or clear test data, that will be consumed by the Scheduler job

# Design

The application is designed to provide a good and understandable baseline for the current features while trying to
make it open for future extensions. It tries its best to separate concerns on all levels to create a good flow of
information throughout different layers without exposing too much of internal structure, while also making it easy for
developers to understand the structures and interactions.

## package structure

- **api/**  
  Contains REST controllers for UI input

- **application/**  
  Contains DTOs, mappers, and application-level orchestration logic.  
  (This layer transforms request DTOs to domain models and vice versa.)

- **common/**  
  Contains shared utilities, error handling

- **domain/**  
  Contains the core business models, repositories and domain services, like TimeEntries, Usr and Client

- **fake_platform/**  
  Contains REST controllers as a fake platform api that reflects an external time recording host (still started with
  the rest of the application)

- **scheduler/**  
  Contains all Scheduler jobs for automated operations (automated system input)

- **security/**  
  Contains all security related services and configurations, like JWT, Authentication and Spring SecurityConfig

## data flow

Incoming data from the UI through the API runs through following layers and back up again:

[ UI ] --API-call--> [ Controller ] → [ Application Service ] → [ Domain Model & Domain Services ] → [ Repository ]

Similarly imported data from an external service runs through the following layers and back up again, but doesn't
return anything to the external service:

[ external service ] | <--import-- [ Scheduler Job ] → [ Application Service ] → [ Domain Model & Domain Services ] → [
Repository ]

## multi-tenant

The application is multi-tenant, this includes user management, authentication and time recordings. These features
all need a client identifier to work that will be stored with the data in the database. Extending the application
for more clients is therefore already provided for the current features.

## extending current features

The currently build features should be easily extendable in multiple ways, which include:

- additional import scheduler jobs for different time recording systems of either currently existing or completely
  new clients (pulling)
- implementing non-user-based APIs for time recording data that is sent to the application (receiving)

# Development setup

## Prerequisites

To run the application locally, the following things are required:

- java21
- maven
- a running postgresql instance with
    - an accessible url
    - a postgresql user and password
    - a postgresql database where the user is owner
- multiple variables set in the environment
    - JWT_SECRET - a Base64-encoded secret
    - POSTGRESQL_URL - the url to the existing database instance
    - POSTGRESQL_USER - username
    - POSTGRESQL_PW - password
    - GOOGLE_TIMERECORDINGS_BASE_URL - host and port of a fake endpoint system (is running in the same instance,
      http://localhost:8080)
    - GOOGLE_TIMERECORDINGS_ENDPOINT - api url for fake endpoint api (is running in the same instance,
      /externalapi/google/timerecordings)
    - GOOGLE_TIMERECORDINGS_APIKEY - some random api-key for fake endpoint access (is running in the same instance,
      will be used on both sides of the connection automatically)

To use the application and endpoints, you have to create a user for a client through calling /register. Both user and 
client will be created. You can then login through /login with your 
created user and client. A JWT token will be returned that you can use for any subsequent call to the API.

For the fake google time recordings platform API hosted at the same time, you can use the API-Key that is set as a 
system variable (see above), but it only works for these endpoints. 

## build

```
mvn clean install
```

## run

```
mvn spring-boot:run
```

## test

This application does include some tests with mockito, mostly written for the business logic of storing time entries in
the database, but there are in no way as many tests as I actually intended to write when starting this project.

```
mvn test
```

# Documentation

Currently, the only documentation is
- this file
- code comments 
- API documentation through OpenAPI (see [api-docs.json](documentation/api-docs.json))
  - can be thrown into https://editor.swagger.io/
  - is also hosted under http://localhost:8080/swagger-ui/index.html when starting the application
    - the UI supports both API-Keys and JWT-Tokens


