# FitTrack

Fitness tracking app with AI coaching tips, built with microservices.

## Tech stack
Java, Spring Boot, Spring Cloud Gateway, Spring Security (JWT),
Apache Kafka, Spring AI with Ollama, PostgreSQL, Docker, React

## Services
| Service | Port | Job |
|---|---|---|
| api-gateway | 8080 | Routing and token check |
| user-service | 8081 | Register and login |
| workout-service | 8082 | Save workouts, publish events |
| ai-coach-service | 8083 | Read events, generate tips |

## Run locally
1. `docker compose up -d`
2. `ollama pull llama3.2`
3. Start the four Spring Boot apps
4. `cd fittrack-ui`, then `npm install` and `npm run dev`

## Known limitations
- Users can read other users' data by changing the ID
- Tips are kept in memore
- The JWT secret and database password are practice values in code

## Features
Sign up and login, workout log with delete, weekly chart, AI coaching tips

