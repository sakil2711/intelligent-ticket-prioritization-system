
from flask import Flask, request, jsonify
import joblib
from sklearn.metrics.pairwise import cosine_similarity
from pathlib import Path

app = Flask(__name__)

# Load model files from the same folder as app.py
BASE_DIR = Path(__file__).resolve().parent

model = joblib.load(BASE_DIR / "ticket_priority_model.pkl")
vectorizer = joblib.load(BASE_DIR / "ticket_tfidf_vectorizer.pkl")



# =========================================================
# PREDICT PRIORITY
# =========================================================

@app.route("/predict", methods=["POST"])
def predict():

    data = request.get_json()

    if not data:
        return jsonify({
            "error": "Request body is required"
        }), 400

    title = data.get("title", "")
    description = data.get("description", "")

    # -----------------------------------------------------
    # VALIDATION
    # -----------------------------------------------------

    if not isinstance(title, str) or not title.strip():

        return jsonify({
            "error": "Title is required"
        }), 400

    if not isinstance(description, str) or not description.strip():

        return jsonify({
            "error": "Description is required"
        }), 400

    # -----------------------------------------------------
    # COMBINE TITLE + DESCRIPTION
    # -----------------------------------------------------

    text = title.strip() + " " + description.strip()

    # -----------------------------------------------------
    # TF-IDF TRANSFORMATION
    # -----------------------------------------------------

    features = vectorizer.transform([text])

    # -----------------------------------------------------
    # PREDICT PRIORITY
    # -----------------------------------------------------

    prediction = model.predict(features)

    priority = str(prediction[0])

    # -----------------------------------------------------
    # SLA BASED ON PRIORITY
    # -----------------------------------------------------

    if priority == "HIGH":

        sla_hours = 4

    elif priority == "MEDIUM":

        sla_hours = 24

    elif priority == "LOW":

        sla_hours = 72

    else:

        sla_hours = 72

    # -----------------------------------------------------
    # RESPONSE
    # -----------------------------------------------------

    return jsonify({
        "priority": priority,
        "sla_hours": sla_hours
    })


# =========================================================
# CHECK DUPLICATE TICKET
# =========================================================

@app.route("/check-duplicate", methods=["POST"])
def check_duplicate():

    data = request.get_json()

    if not data:

        return jsonify({
            "error": "Request body is required"
        }), 400

    title = data.get("title", "")
    description = data.get("description", "")

    existing_tickets = data.get(
        "existingTickets",
        []
    )

    # -----------------------------------------------------
    # VALIDATE NEW TICKET
    # -----------------------------------------------------

    if not isinstance(title, str) or not title.strip():

        return jsonify({
            "error": "Title is required"
        }), 400

    if not isinstance(description, str) or not description.strip():

        return jsonify({
            "error": "Description is required"
        }), 400

    # -----------------------------------------------------
    # VALIDATE EXISTING TICKETS
    # -----------------------------------------------------

    if not isinstance(existing_tickets, list):

        return jsonify({
            "error": "existingTickets must be a list"
        }), 400

    # -----------------------------------------------------
    # IF THERE ARE NO EXISTING TICKETS
    # -----------------------------------------------------

    if len(existing_tickets) == 0:

        return jsonify({
            "isDuplicate": False,
            "similarity": 0.0,
            "similarTicketId": None,
            "similarTicketTitle": None,
            "threshold": 70
        })

    # -----------------------------------------------------
    # CREATE TEXT FOR NEW TICKET
    # -----------------------------------------------------

    new_text = (
        title.strip()
        + " "
        + description.strip()
    )

    # -----------------------------------------------------
    # CREATE TEXT FOR EXISTING TICKETS
    # -----------------------------------------------------

    existing_texts = []

    valid_tickets = []

    for ticket in existing_tickets:

        if not isinstance(ticket, dict):

            continue

        existing_title = str(
            ticket.get("title", "")
        ).strip()

        existing_description = str(
            ticket.get("description", "")
        ).strip()

        existing_text = (
            existing_title
            + " "
            + existing_description
        )

        # Ignore completely empty tickets
        if not existing_text.strip():

            continue

        existing_texts.append(
            existing_text
        )

        valid_tickets.append(
            ticket
        )

    # -----------------------------------------------------
    # NO VALID EXISTING TICKETS
    # -----------------------------------------------------

    if len(existing_texts) == 0:

        return jsonify({
            "isDuplicate": False,
            "similarity": 0.0,
            "similarTicketId": None,
            "similarTicketTitle": None,
            "threshold": 70
        })

    # -----------------------------------------------------
    # TF-IDF VECTORIZATION
    # -----------------------------------------------------

    new_vector = vectorizer.transform(
        [new_text]
    )

    existing_vectors = vectorizer.transform(
        existing_texts
    )

    # -----------------------------------------------------
    # CALCULATE COSINE SIMILARITY
    # -----------------------------------------------------

    similarities = cosine_similarity(
        new_vector,
        existing_vectors
    )[0]

    # -----------------------------------------------------
    # FIND MOST SIMILAR TICKET
    # -----------------------------------------------------

    best_index = similarities.argmax()

    best_similarity = float(
        similarities[best_index]
    )

    best_ticket = valid_tickets[
        best_index
    ]

    # Convert 0-1 similarity into percentage
    similarity_percentage = (
        best_similarity * 100
    )

    # -----------------------------------------------------
    # DUPLICATE THRESHOLD
    # -----------------------------------------------------

    threshold = 70.0

    is_duplicate = (
        similarity_percentage >= threshold
    )

    # -----------------------------------------------------
    # BEST TICKET INFORMATION
    # -----------------------------------------------------

    similar_ticket_id = best_ticket.get(
        "id",
        None
    )

    similar_ticket_title = best_ticket.get(
        "title",
        None
    )

    # -----------------------------------------------------
    # RESPONSE
    # -----------------------------------------------------

    return jsonify({

        "isDuplicate": is_duplicate,

        "similarity": round(
            similarity_percentage,
            2
        ),

        "similarTicketId":
            similar_ticket_id,

        "similarTicketTitle":
            similar_ticket_title,

        "threshold":
            threshold
    })


# =========================================================
# HEALTH CHECK
# =========================================================

@app.route("/", methods=["GET"])
def health_check():

    return jsonify({
        "status": "AI service is running",
        "endpoints": [
            "/predict",
            "/check-duplicate"
        ]
    })


# =========================================================
# START FLASK SERVER
# =========================================================

if __name__ == "__main__":

    app.run(
        host="127.0.0.1",
        port=5000,
        debug=False
    )