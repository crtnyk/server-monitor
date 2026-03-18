.PHONY: build run test clean db-up db-down

build:
	./mvnw clean package -DskipTests

run:
	SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run

test:
	./mvnw test

clean:
	./mvnw clean

db-up:
	docker run -d --name servermonitor-db \
		-e POSTGRES_DB=servermonitor \
		-e POSTGRES_USER=servermonitor \
		-e POSTGRES_PASSWORD=servermonitor \
		-p 5432:5432 \
		postgres:16-alpine

db-down:
	docker stop servermonitor-db && docker rm servermonitor-db
