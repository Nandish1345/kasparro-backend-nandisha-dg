APP_NAME=kasparro-backend

up:
	mvn clean package -DskipTests
	docker-compose up --build -d

down:
	docker-compose down

test:
	mvn test

logs:
	docker-compose logs -f app
