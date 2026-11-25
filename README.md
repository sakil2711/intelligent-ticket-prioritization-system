# Intelligent Ticket Prioritization and SLA Prediction System

A ticket management application built with Java Spring Boot, MySQL, Python Flask, and machine-learning models.

## Project structure

- `src/` – Spring Boot application, REST APIs, security, services, and static frontend pages.
- `ml/` – Flask prediction service, model training scripts, trained model artifacts, and training data.
- `pom.xml` – Maven build configuration.

## Technologies

- Java 21, Spring Boot, Spring Security, Spring Data JPA
- MySQL
- Python, Flask, scikit-learn, TF-IDF, Logistic Regression
- HTML, CSS, JavaScript
- Maven, Git

## Configuration

Do not commit passwords or secret values. Configure these environment variables locally:

- `DB_URL` – JDBC URL for your MySQL database
- `DB_USERNAME` – MySQL username
- `DB_PASSWORD` – MySQL password
- `GMAIL_USERNAME` and `GMAIL_APP_PASSWORD` – optional email configuration
- `INITIAL_AGENT_NAME`, `INITIAL_AGENT_EMAIL`, `INITIAL_AGENT_PASSWORD` – optional initial agent account

The application properties file provides a local MySQL URL and `root` username as defaults, but the database password must be supplied through `DB_PASSWORD`.

## Run the Python ML service

From the `ml` directory:

```bash
python -m venv .venv
# Windows:
.venv\Scripts\activate
# macOS/Linux:
source .venv/bin/activate

pip install -r requirements.txt
python app.py
```

The Flask service runs locally on port 5000.

## Run the Spring Boot application

From the project root, configure the database environment variables, then run:

```bash
# Windows:
mvnw.cmd spring-boot:run

# macOS/Linux:
./mvnw spring-boot:run
```

The Spring Boot application uses port 8080 by default.

## Security note

Never commit `.env` files, passwords, personal credentials, production database dumps, or real ticket attachments. The `uploads/` and Maven `target/` directories are excluded from Git.
