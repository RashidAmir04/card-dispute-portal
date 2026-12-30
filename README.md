# Card Dispute Resolution Portal
Customers raise card disputes, an LLM service sorts them, and agents resolve them.

Stack: Java 17, Spring Boot, Spring Security (JWT), PostgreSQL, Docker, Salesforce, React, Gemini API.

## Run (three terminals; needs JDK 17, Maven, Node 20)
    export GEMINI_API_KEY=your-key && mvn -f triage-service/pom.xml spring-boot:run
    export DEMO_PASSWORD=choose-one DB_PASSWORD=choose-one JWT_SECRET=at-least-32-random-characters
    docker compose up -d db &&  mvn -f dispute-service/pom.xml spring-boot:run
    cd frontend && npm install && npm run dev

Docker Compose also needs those variables in that terminal. Open http://localhost:5173 and sign in as `customer` or `agent`.

## Limits
Two demo users held in memory; production needs stored, hashed passwords and HTTPS. Use only made-up data.

## Run with Docker
Create a `.env` file (git ignores it):

    DEMO_PASSWORD=choose-one
    DB_PASSWORD=choose-one
    JWT_SECRET=at-least-32-random-characters
    GEMINI_API_KEY=your-key
    # optional Salesforce sync
    SF_DOMAIN=yourorg.my.salesforce.com
    SF_CLIENT_ID=...
    SF_CLIENT_SECRET=...

Then run `docker compose up --build` and open http://localhost:5173.

## Salesforce setup (high-priority disputes become Cases)
1. Sign up for a free Developer Edition org.
2. Create an External Client App (or Connected App), enable OAuth with the `api` scope and the Client Credentials flow, and choose a "run as" user.
3. Copy the consumer key, secret and your My Domain into `.env`.
4. In Developer Console, create a trigger on Case and paste `salesforce/EscalateDisputeCase.trigger`.
