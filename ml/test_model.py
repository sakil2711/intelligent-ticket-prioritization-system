import joblib


# Load model and vectorizer
model = joblib.load("ticket_priority_model.pkl")
vectorizer = joblib.load("ticket_tfidf_vectorizer.pkl")

# Test ticket
# Test 3 different tickets

tickets = [
    (
        "Credit card payment declined",
        "The customer cannot complete the payment and the transaction is failing."
    ),
    (
        "Cannot access account",
        "The user is unable to log into the account because the login keeps failing."
    ),
    (
        "Website completely down",
        "The application is unavailable and several customers cannot access the service."
    ),
    (
        "Unable to upload resume",
        "The customer receives an error when uploading a resume document."
    ),
    (
        "Notification problem",
        "The user is not receiving some application notifications."
    ),
    (
        "Dashboard loading slowly",
        "The dashboard takes a long time to load but other features are working."
    ),
    (
        "What are your office hours?",
        "I want to know the normal working hours of the office."
    ),
    (
        "How can I change my password?",
        "I need information about the steps to change my password."
    ),
    (
        "Application feature information",
        "I would like to know what features are available in the application."
    )
]

for title, description in tickets:

    # Combine title and description
    text = title + " " + description

    # Convert text into TF-IDF features
    X = vectorizer.transform([text])

    # Predict priority
    prediction = model.predict(X)

    print("Title:", title)
    print("Predicted Priority:", prediction[0])
    print("-----------------------------")