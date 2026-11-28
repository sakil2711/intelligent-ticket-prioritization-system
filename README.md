# Intelligent Ticket Prioritization & SLA Prediction System

An AI-powered ticket management application that combines **Java Spring Boot** and **Machine Learning** to automate ticket prioritization, improve workload distribution, and support SLA management.

## Overview

The Intelligent Ticket Prioritization & SLA Prediction System is designed to streamline technical support operations by managing tickets and using machine learning to assist with priority prediction.

The application integrates a Spring Boot backend with a Python Flask-based machine learning service and a MySQL database.

## Key Features

- **Ticket Management:** Create, view, update, and delete support tickets.
- **AI-Based Priority Prediction:** Predict ticket priority using a machine learning model.
- **SLA Management:** Track ticket SLA information and monitor SLA status.
- **Ticket Assignment:** Support intelligent ticket assignment and workload distribution.
- **Dashboard:** View ticket statistics, SLA information, and ticket summaries.
- **Search and Filtering:** Search, filter, sort, and paginate ticket records.
- **Status Management:** Update ticket statuses and monitor progress.
- **Authentication:** Spring Security integration.
- **Email Configuration:** Optional Gmail-based email notifications.

## Technology Stack

| Category | Technologies |
|---|---|
| Backend | Java 21, Spring Boot |
| Security | Spring Security |
| APIs | REST APIs |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Machine Learning | Python, Scikit-learn |
| ML Service | Flask |
| NLP | TF-IDF, Logistic Regression |
| Frontend | HTML, CSS, JavaScript |
| Build Tool | Maven |
| Version Control | Git, GitHub |

## System Architecture

The application uses a two-service architecture:

1. **Spring Boot Service:** Handles application logic, REST APIs, authentication, ticket management, and database operations.
2. **Python ML Service:** Processes ticket information and provides machine learning-based priority predictions.

Both services work together to provide ticket management and AI-assisted prioritization.

```text
             User Interface
          (HTML, CSS, JavaScript)
                    |
                    v
          Spring Boot Backend
              (Java 21)
                    |
          +---------+---------+
          |                   |
          v                   v
      MySQL Database     Python Flask API
                              |
                              v
                       ML Prediction Model
                       (TF-IDF + Logistic
                          Regression)
```

## Project Structure

```text
intelligent-ticket-prioritization-system/
│
├── .mvn/
│   └── wrapper/
│
├── ml/
│   ├── app.py
│   ├── requirements.txt
│   ├── train_model.py
│   ├── test_model.py
│   ├── training_data.csv
│   ├── ticket_priority_model.pkl
│   └── ticket_tfidf_vectorizer.pkl
│
├── src/
│   └── main/
│       ├── java/
│       └── resources/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
├── README.md
└── .gitignore
```

## Getting Started

Follow these instructions to run the project locally.

### Prerequisites

Install the following:

- Java JDK 21
- Python
- MySQL Server
- Git
- Maven (optional, as Maven Wrapper is included)

### 1. Clone the Repository

```bash
git clone https://github.com/sakil2711/intelligent-ticket-prioritization-system.git
```

Navigate to the project directory:

```bash
cd intelligent-ticket-prioritization-system
```

### 2. Configure MySQL Database

Start your MySQL server and create the database:

```sql
CREATE DATABASE intelligent_ticket_db;
```

Configure the following environment variables:

```text
DB_URL=jdbc:mysql://localhost:3306/intelligent_ticket_db
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
```

Optional Gmail configuration:

```text
GMAIL_USERNAME=your_email@gmail.com
GMAIL_APP_PASSWORD=your_gmail_app_password
```

Optional initial agent configuration:

```text
INITIAL_AGENT_NAME=Agent Name
INITIAL_AGENT_EMAIL=agent@example.com
INITIAL_AGENT_PASSWORD=your_password
```

Never upload actual passwords or credentials to GitHub.

### 3. Run the Python ML Service

Open a terminal and navigate to the ML directory:

```bash
cd ml
```

Create a virtual environment:

```bash
python -m venv .venv
```

Activate it on Windows:

```bash
.venv\Scripts\activate
```

Activate it on macOS/Linux:

```bash
source .venv/bin/activate
```

Install dependencies:

```bash
pip install -r requirements.txt
```

Start the Flask application:

```bash
python app.py
```

The ML service runs on:

```text
http://localhost:5000
```

### 4. Run the Spring Boot Application

Open another terminal in the project root directory.

On Windows:

```bash
mvnw.cmd spring-boot:run
```

On macOS/Linux:

```bash
./mvnw spring-boot:run
```

The Spring Boot application runs on:

```text
http://localhost:8080
```

## Machine Learning Approach

The project uses the following machine learning technologies:

- **TF-IDF:** Converts ticket text into numerical features.
- **Logistic Regression:** Used for ticket priority classification.
- **Scikit-learn:** Used for model training and prediction.

The trained model and vectorizer are stored as serialized `.pkl` files and used by the Flask prediction service.

## Future Enhancements

- Deploy the application to a cloud platform.
- Improve model accuracy with a larger and more diverse dataset.
- Add advanced analytics and reporting.
- Enhance automated ticket assignment.
- Introduce more comprehensive monitoring and notifications.

## Author

**Sakil Sk**

Computer Science Engineering Student

- GitHub: [@sakil2711](https://github.com/sakil2711)
- LinkedIn: [sakilsk](https://linkedin.com/in/sakilsk)

---

⭐ If you find this project interesting, consider giving the repository a star!
