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
<img width="1917" height="1016" alt="image" src="https://github.com/user-attachments/assets/7aea0273-0870-4b5a-b58f-f14e503ac1c7" />
<img width="1906" height="965" alt="image" src="https://github.com/user-attachments/assets/a87a2579-062f-4517-a4f4-0ce8155bd244" />
<img width="1902" height="1016" alt="image" src="https://github.com/user-attachments/assets/d2a9ae3f-d6f6-432d-8c23-368e49f709c1" />


