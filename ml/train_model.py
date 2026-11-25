import pandas as pd
import joblib
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, classification_report, confusion_matrix

df = pd.read_csv("training_data.csv")
required = {"title", "description", "priority"}
if not required.issubset(df.columns):
    raise ValueError("training_data.csv must contain title, description, priority")

df = df.dropna(subset=["title", "description", "priority"])
df["text"] = df["title"].astype(str) + " " + df["description"].astype(str)

vectorizer = TfidfVectorizer(
    lowercase=True,
    stop_words="english",
    ngram_range=(1, 2)
)

X = vectorizer.fit_transform(df["text"])
y = df["priority"]

X_train, X_test, y_train, y_test = train_test_split(
    X, y,
    test_size=0.20,
    random_state=42,
    stratify=y
)

model = LogisticRegression(
    max_iter=1000,
    class_weight="balanced",
    random_state=42
)

model.fit(X_train, y_train)

y_pred = model.predict(X_test)

print("=" * 60)
print("MODEL TRAINING COMPLETED")
print("=" * 60)
print(f"Total samples: {len(df)}")
print(f"Training samples: {len(y_train)}")
print(f"Testing samples: {len(y_test)}")
print("\nClass distribution:")
print(y.value_counts())
print(f"\nAccuracy: {accuracy_score(y_test, y_pred) * 100:.2f}%")
print("\nClassification Report:")
print(classification_report(y_test, y_pred))
print("\nConfusion Matrix (HIGH, MEDIUM, LOW):")
print(confusion_matrix(y_test, y_pred, labels=["HIGH", "MEDIUM", "LOW"]))

joblib.dump(model, "ticket_priority_model.pkl")
joblib.dump(vectorizer, "ticket_tfidf_vectorizer.pkl")

print("\nSaved:")
print("ticket_priority_model.pkl")
print("ticket_tfidf_vectorizer.pkl")
