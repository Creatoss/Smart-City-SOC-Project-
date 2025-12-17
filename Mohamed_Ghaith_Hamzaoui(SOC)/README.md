# SOC Smart City Management System

A comprehensive microservices-based smart city management system implementing multiple service-oriented architectures (REST, GraphQL, SOAP, gRPC) with a modern web interface.

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Services](#services)
- [Technologies](#technologies)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Project Structure](#project-structure)
- [Development](#development)
- [Contributing](#contributing)

## 🌟 Overview

This project is a Service-Oriented Computing (SOC) application designed to manage various aspects of a smart city infrastructure, including:

- **Public Transportation**: Real-time bus/metro tracking, schedules, and route management
- **Air Quality Monitoring**: Environmental data collection and analysis across city zones
- **Emergency Management**: Real-time emergency alert system with location-based services
- **Unified Dashboard**: GraphQL-based centralized dashboard aggregating all services

The system demonstrates the implementation of different web service protocols and architectural patterns in a real-world scenario.

### 🎓 Educational Purpose

This project is specifically designed as an **educational tool for understanding multi-service architecture patterns and request orchestration workflows**. It showcases how:

- **Request Flow**: Client requests traverse through a centralized API Gateway that intelligently routes them to appropriate microservices based on path predicates
- **Service Decoupling**: Each service operates independently with its own database, technology stack, and communication protocol (REST, SOAP, GraphQL, gRPC)
- **Protocol Diversity**: Demonstrates practical implementation of multiple web service protocols in a single ecosystem
- **Data Orchestration**: Shows how aggregated data flows between services and how a GraphQL layer can unify disparate data sources
- **Container Orchestration**: Uses Docker Compose to manage service lifecycle, dependencies, and inter-service communication

Students and developers can use this project to understand how enterprise microservice systems are architected, deployed, and how requests are intelligently routed and processed across multiple heterogeneous services.

## 🏗️ Architecture

The application follows a microservices architecture pattern with:

- **API Gateway** (Spring Cloud Gateway) - Single entry point routing to all services
- **Service Layer** - Multiple independent services using different protocols
- **Data Layer** - PostgreSQL database for persistent storage
- **Presentation Layer** - Next.js-based responsive web interface

### Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                     Client UI (Next.js)                      │
│                      Port: 3000                              │
└──────────────────────────┬──────────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────────┐
│              API Gateway (Spring Cloud)                      │
│                      Port: 8080                              │
└──────┬───────────┬──────────┬──────────┬────────────────────┘
       │           │          │          │
       ▼           ▼          ▼          ▼
┌──────────┐ ┌─────────┐ ┌────────┐ ┌──────────┐
│   REST   │ │GraphQL  │ │  SOAP  │ │  gRPC    │
│  :8081   │ │ :8083   │ │ :8082  │ │  :8084   │
│Transport │ │Dashboard│ │Air Qly │ │Emergency │
└─────┬────┘ └────┬────┘ └───┬────┘ └────┬─────┘
      │           │          │           │
      └───────────┴──────────┴───────────┘
                   │
        ┌──────────▼──────────┐
        │   PostgreSQL DB     │
        │     Port: 5432      │
        └─────────────────────┘
```

## 🚀 Services

### 1. **Gateway Service** (Port 8080)

- **Technology**: Spring Cloud Gateway
- **Purpose**: API Gateway routing all requests to appropriate microservices
- **Features**:
  - Centralized routing
  - CORS configuration
  - Load balancing
  - Request/Response filtering

### 2. **Public Transport Service** (Port 8081)

- **Technology**: Spring Boot REST API
- **Protocol**: REST/HTTP
- **Features**:
  - Real-time transport line management
  - Bus/Metro schedules and stops
  - Traffic alerts and status monitoring
  - Route connections and transfers
  - OpenAPI/Swagger documentation
- **Endpoints**: `/api/**`

### 3. **Air Quality Service** (Port 8082)

- **Technology**: Spring Boot with Spring WS
- **Protocol**: SOAP/XML
- **Features**:
  - Air Quality Index (AQI) measurements by zone
  - Pollutant tracking (PM2.5, PM10, CO2, NO2, O3)
  - Zone comparison analytics
  - Historical data tracking
  - WSDL-based service definition
- **WSDL**: `/ws/airquality.wsdl`

### 4. **Dashboard GraphQL Service** (Port 8083)

- **Technology**: NestJS with Apollo GraphQL
- **Protocol**: GraphQL
- **Features**:
  - Unified data aggregation from all services
  - Real-time statistics and analytics
  - Flexible querying with GraphQL
  - Data federation across services
  - Support for subscriptions
- **Endpoint**: `/graphql`
- **Playground**: Available in development mode

### 5. **Emergency gRPC Service** (Port 8084)

- **Technology**: Python gRPC
- **Protocol**: gRPC/Protocol Buffers
- **Features**:
  - Real-time emergency alert system
  - Bi-directional streaming
  - Location-based emergency tracking
  - Area status checking
  - Emergency type classification (Accident, Fire, Medical, Security)
- **Proto File**: `emergency.proto`

### 6. **Client UI** (Port 3000)

- **Technology**: Next.js 16, React 19, TypeScript
- **Features**:
  - Responsive dashboard interface
  - Real-time data visualization with Recharts
  - Dark/Light theme support
  - Component library with Radix UI & shadcn/ui
  - Transport overview and scheduling
  - Air quality monitoring panels
  - Emergency alerts display

## 🛠️ Technologies

### Backend

- **Java 17** - Spring Boot 3.4.12
- **Node.js** - NestJS 11.x
- **Python 3.x** - gRPC server
- **Spring Cloud Gateway** - API routing
- **Spring Data JPA** - Database ORM
- **Spring WS** - SOAP web services
- **Apollo Server** - GraphQL implementation

### Frontend

- **Next.js 16** - React framework
- **React 19** - UI library
- **TypeScript** - Type safety
- **Tailwind CSS 4** - Styling
- **Radix UI** - Headless components
- **Recharts** - Data visualization

### Database

- **PostgreSQL 16** - Relational database

### DevOps

- **Docker & Docker Compose** - Containerization
- **Maven** - Java build tool
- **npm/pnpm** - Node package managers

## 📦 Prerequisites

Ensure you have the following installed:

- **Docker Desktop** (with Docker Compose)
- **Java JDK 17+** (for local development)
- **Node.js 18+** and **npm/pnpm** (for frontend)
- **Python 3.8+** (for gRPC service)
- **Maven 3.6+** (for Spring Boot services)

## 💻 Installation

### Clone the Repository

```bash
git clone <repository-url>
cd Mohamed_Ghaith_Hamzaoui\(SOC\)
```

### Build Docker Images

Build all service images:

```bash
# Build Gateway
cd Getway
docker build -t soc-gateway .

# Build Public Transport Service (REST)
cd ../PublicTransport
docker build -t soc-rest .

# Build Dashboard GraphQL Service
cd ../dashboard-graphql-service
docker build -t soc-graphql .

# Build Air Quality Service (SOAP)
cd ../air-quality-service
docker build -t soc-soap .

# Build Emergency gRPC Service
cd ../emergency-python-grpc
docker build -t soc-grpc .

# Return to root
cd ..
```

## ⚙️ Configuration

### Environment Variables

Each service uses environment variables for configuration. Key variables:

**Database Configuration** (all Java services):

```properties
DATABASE_URL=<Your_Data_Base_Url>
DATABASE_USERNAME=<Your_Data_Base_UserName>
DATABASE_PASSWORD=<Your_data_Base_Password>
```

**Service Ports**:

- Gateway: `8080`
- REST (Transport): `8081`
- SOAP (Air Quality): `8082`
- GraphQL (Dashboard): `8083`
- gRPC (Emergency): `8084`
- PostgreSQL: `5432`
- Client UI: `3000`

### Application Configuration Files

- **Gateway**: [Getway/src/main/resources/application.yaml](Getway/src/main/resources/application.yaml)
- **Transport**: [PublicTransport/src/main/resources/application.properties](PublicTransport/src/main/resources/application.properties)
- **Air Quality**: [air-quality-service/src/main/resources/application.properties](air-quality-service/src/main/resources/application.properties)
- **Dashboard**: [dashboard-graphql-service/.env](dashboard-graphql-service/.env)
- **Emergency**: [emergency-python-grpc/.env](emergency-python-grpc/.env)

## 🚀 Running the Application

### Docker Compose Configuration

The project uses Docker Compose to orchestrate all services in isolated containers with automatic networking and dependency management. The `docker-compose.yml` file defines:

**Services Configuration**:

```yaml
version: "3.9"

services:
  db:
    image: postgres:16
    container_name: soc-db
    environment:
      POSTGRES_DB: soc
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: enicar2024
    ports:
      - "5432:5432"
    volumes:
      - db-data:/var/lib/postgresql/data

  gateway:
    image: soc-gateway
    build:
      context: ./Getway
      dockerfile: Dockerfile
    environment:
      DATABASE_URL: jdbc:postgresql://db:5432/soc
      DATABASE_USERNAME: postgres
      DATABASE_PASSWORD: enicar2024
    depends_on:
      - db
      - graphql
      - soap
      - rest
      - grpc
    ports:
      - "8080:8080"

  rest:
    image: soc-rest
    build:
      context: ./PublicTransport
      dockerfile: Dockerfile
    environment:
      DATABASE_URL: jdbc:postgresql://db:5432/soc
      DATABASE_USERNAME: postgres
      DATABASE_PASSWORD: enicar2024
    ports:
      - "8081:8081"
    depends_on:
      - db

  graphql:
    image: soc-graphql
    build:
      context: ./dashboard-graphql-service
      dockerfile: Dockerfile
    environment:
      DATABASE_URL: jdbc:postgresql://db:5432/soc
      DATABASE_USERNAME: postgres
      DATABASE_PASSWORD: enicar2024
    ports:
      - "8083:3000"
    depends_on:
      - db

  soap:
    image: soc-soap
    build:
      context: ./air-quality-service
      dockerfile: Dockerfile
    environment:
      DATABASE_URL: jdbc:postgresql://db:5432/soc
      DATABASE_USERNAME: postgres
      DATABASE_PASSWORD: enicar2024
    ports:
      - "8082:8082"
    depends_on:
      - db

  grpc:
    image: soc-grpc
    build:
      context: ./emergency-python-grpc
      dockerfile: Dockerfile
    environment:
      DATABASE_URL: jdbc:postgresql://db:5432/soc
      DATABASE_USERNAME: postgres
      DATABASE_PASSWORD: enicar2024
    ports:
      - "8084:8084"
    depends_on:
      - db

volumes:
  db-data:
```

**Key Configuration Features**:

- **Build Context**: Each service has a `build` section specifying its directory and Dockerfile for automated image building
- **Environment Variables**: Database credentials are injected at runtime (customize in production)
- **Port Mapping**: Each service exposes its port (e.g., `8082:8082` maps container port 8082 to host port 8082)
- **Dependencies**: Services declare their dependencies (e.g., all services depend on `db`, gateway depends on all services)
- **Named Volumes**: `db-data` volume persists PostgreSQL data across container restarts
- **Internal Networking**: Docker Compose creates a network allowing services to communicate by service name (e.g., `http://soap:8082`)

### Using Docker Compose (Recommended)

Start all services with a single command:

```bash
docker-compose up -d
```

This will start:

- PostgreSQL database
- All microservices (Gateway, REST, GraphQL, SOAP, gRPC)

Check service status:

```bash
docker-compose ps
```

View logs:

```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f gateway
docker-compose logs -f rest
```

Stop all services:

```bash
docker-compose down
```

### Running Individual Services (Development)

#### Gateway Service

```bash
cd Getway
./mvnw spring-boot:run
```

#### Public Transport Service (REST)

```bash
cd PublicTransport
./mvnw spring-boot:run
```

#### Air Quality Service (SOAP)

```bash
cd air-quality-service
./mvnw spring-boot:run
```

#### Dashboard GraphQL Service

```bash
cd dashboard-graphql-service
npm install
npm run start:dev
```

#### Emergency gRPC Service

```bash
cd emergency-python-grpc
pip install -r requirements.txt
python server.py
```

#### Client UI

```bash
cd SOC-Client-UI
pnpm install
pnpm dev
```

## 📚 API Documentation

### REST API (Public Transport)

- **Base URL**: `http://localhost:8080/api`
- **Swagger UI**: `http://localhost:8081/swagger-ui/index.html`
- **OpenAPI Docs**: `http://localhost:8081/api-docs`

**Key Endpoints**:

- `GET /api/lines` - List all transport lines
- `GET /api/stops` - List all stops
- `GET /api/schedules` - Get schedules
- `GET /api/connections` - Find connections between stops
- `GET /api/alerts` - Get traffic alerts
- `GET /api/traffic-status` - Current traffic status

### SOAP API (Air Quality)

- **Base URL**: `http://localhost:8080/ws`
- **WSDL**: `http://localhost:8082/ws/airquality.wsdl`

**Operations**:

- `GetAQI` - Get Air Quality Index for a zone
- `GetPollutant` - Get specific pollutant measurements
- `CompareZones` - Compare air quality between zones

**Example SOAP Request**:

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:air="http://soap.domain/Soc/com">
   <soapenv:Header/>
   <soapenv:Body>
      <air:GetAQIRequest>
         <air:zoneId>1</air:zoneId>
      </air:GetAQIRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

### GraphQL API (Dashboard)

- **Endpoint**: `http://localhost:8080/graphql`
- **GraphQL Playground**: `http://localhost:8083/graphql` (dev mode)

**Example Query**:

```graphql
query {
  getDashboardStatistics(timeRange: { range: TODAY }) {
    airQuality {
      averageAQI
      trend
      zones {
        zoneName
        currentAQI
        dominantPollutant
      }
    }
    transport {
      totalLines
      activeLines
      totalStops
      averageTrafficStatus
    }
    emergencies {
      activeCount
      resolvedCount
      byType {
        type
        count
      }
    }
  }
}
```

### gRPC API (Emergency)

- **Port**: `8084`
- **Proto File**: [emergency-python-grpc/emergency.proto](emergency-python-grpc/emergency.proto)

**Service Methods**:

- `SendAlert` - Report new emergency
- `StreamEmergencies` - Real-time emergency stream
- `CheckArea` - Check emergency status in area

**Example Python Client**:

```python
import grpc
import emergency_pb2
import emergency_pb2_grpc

channel = grpc.insecure_channel('localhost:8084')
stub = emergency_pb2_grpc.EmergencyServiceStub(channel)

request = emergency_pb2.EmergencyRequest(
    type='ACCIDENT',
    latitude=36.8065,
    longitude=10.1815,
    description='Traffic accident on highway',
    severity=3,
    reporter_id='user123'
)

response = stub.SendAlert(request)
print(f"Emergency ID: {response.emergency_id}")
```

## 📁 Project Structure

```
Mohamed_Ghaith_Hamzaoui(SOC)/
├── air-quality-service/           # SOAP Service (Spring Boot)
│   ├── src/main/java/com/Soc/air_quality_service/
│   │   ├── config/                # SOAP configuration
│   │   ├── domain/                # Entities and SOAP models
│   │   │   └── soap/              # SOAP request/response objects
│   │   ├── repository/            # JPA repositories
│   │   └── service/               # Business logic
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── wsdl/                  # WSDL schema definitions
│   ├── Dockerfile
│   └── pom.xml
│
├── dashboard-graphql-service/     # GraphQL Service (NestJS)
│   ├── src/
│   │   ├── graphql/
│   │   │   ├── resolvers/         # GraphQL resolvers
│   │   │   ├── schema/            # GraphQL schema definitions
│   │   │   └── services/          # Service aggregation logic
│   │   ├── common/interceptors/   # Request interceptors
│   │   ├── app.module.ts
│   │   └── main.ts
│   ├── Dockerfile
│   ├── package.json
│   └── tsconfig.json
│
├── emergency-python-grpc/         # gRPC Service (Python)
│   ├── emergency.proto            # Protocol Buffer definition
│   ├── emergency_pb2.py           # Generated protobuf code
│   ├── emergency_pb2_grpc.py      # Generated gRPC code
│   ├── server.py                  # gRPC server implementation
│   ├── client.py                  # Test client
│   ├── requirements.txt
│   └── Dockerfile
│
├── Getway/                        # API Gateway (Spring Cloud)
│   ├── src/main/resources/
│   │   └── application.yaml       # Gateway routes configuration
│   ├── Dockerfile
│   └── pom.xml
│
├── PublicTransport/               # REST Service (Spring Boot)
│   ├── src/main/java/PublicTransport/
│   │   ├── configurations/        # Configs & DB seeding
│   │   ├── controllers/           # REST controllers
│   │   ├── dtos/                  # Data transfer objects
│   │   ├── entities/              # JPA entities
│   │   ├── mappers/               # Entity-DTO mappers
│   │   ├── repositories/          # JPA repositories
│   │   └── services/              # Business logic
│   ├── src/main/resources/
│   │   └── application.properties
│   ├── Dockerfile
│   └── pom.xml
│
├── SOC-Client-UI/                 # Frontend (Next.js)
│   ├── app/                       # Next.js app directory
│   │   ├── layout.tsx
│   │   └── page.tsx
│   ├── components/                # React components
│   │   ├── dashboard.tsx
│   │   ├── air-quality-panel.tsx
│   │   ├── alerts-panel.tsx
│   │   ├── transport-overview.tsx
│   │   └── ui/                    # Reusable UI components
│   ├── lib/                       # Utilities
│   ├── package.json
│   └── tsconfig.json
│
├── docker-compose.yml             # Multi-container orchestration
└── README.md                      # This file
```

## 🔧 Development

### Adding New Features

#### REST Service (Public Transport)

1. Create entity in `entities/`
2. Create repository in `repositories/`
3. Implement service in `services/`
4. Create DTOs in `dtos/`
5. Implement controller in `controllers/`

#### GraphQL Service (Dashboard)

1. Define types in `schema/dashboard.schema.ts`
2. Add resolver methods in `resolvers/dashboard.resolver.ts`
3. Implement service logic in `services/dashboard.service.ts`

#### SOAP Service (Air Quality)

1. Update XSD schema in `wsdl/AirQualityService.xsd`
2. Generate Java classes (Maven will do this automatically)
3. Implement endpoint in `endpoint/`
4. Add service logic in `service/impl/`

#### gRPC Service (Emergency)

1. Update `emergency.proto`
2. Regenerate Python code: `python -m grpc_tools.protoc -I. --python_out=. --grpc_python_out=. emergency.proto`
3. Implement service methods in `server.py`

### Database Migrations

The services use JPA with `ddl-auto` settings:

- **Development**: `update` (auto-update schema)
- **Production**: Consider using Flyway or Liquibase

To reset database:

```bash
docker-compose down -v
docker-compose up -d
```

### Testing

#### Backend Services

```bash
# Maven tests
cd <service-directory>
./mvnw test

# NestJS tests
cd dashboard-graphql-service
npm run test
npm run test:e2e
```

#### Frontend

```bash
cd SOC-Client-UI
pnpm test
```

### Code Quality

- **Java**: Spring Boot conventions, Lombok for boilerplate reduction
- **TypeScript**: ESLint + Prettier configurations included
- **Python**: Follow PEP 8 standards

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Commit Convention

```
feat: Add new feature
fix: Bug fix
docs: Documentation changes
style: Code style changes
refactor: Code refactoring
test: Test additions or modifications
chore: Build process or auxiliary tool changes
```

## 📄 License

This project is part of an academic project for Service-Oriented Computing course.

## 👥 Authors

**Mohamed Ghaith Hamzaoui** - ENICAR Student

## 🙏 Acknowledgments

- ENICAR - École Nationale d'Ingénieurs de Carthage
- Service-Oriented Computing Course Instructors
- Open Source Community

## 📞 Support

For questions or support, please contact:

- Email: Mohamedghaith.hamzaoui@enicar.ucar.tn

---

**Note**: This is an educational project demonstrating various web service technologies and architectural patterns. It is not intended for production use without proper security hardening and scalability considerations.
