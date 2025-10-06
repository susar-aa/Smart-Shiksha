import pandas as pd
import numpy as np
from sklearn.model_selection import train_test_split
from sklearn.preprocessing import StandardScaler
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import confusion_matrix, classification_report, accuracy_score
import matplotlib.pyplot as plt
import joblib # <-- IMPORT JOBLIB

# ---------------------------------------------------
# ------------- LOAD & PREPARE ----------------------
# ---------------------------------------------------
# Change path if needed
df = pd.read_csv("Student_performance_data _.csv")

# Create binary target: pass=1 (GradeClass >= 2), fail=0
if "GradeClass" not in df.columns:
    raise ValueError("Expected 'GradeClass' column not found in the CSV.")

df["pass"] = (df["GradeClass"] >= 2).astype(int)

# Optional: show basic class balance
print("Class balance (0=fail, 1=pass):")
print(df["pass"].value_counts(dropna=False), "\n")

# Columns to drop from features (IDs, direct leak of target, etc.)
drop_cols = ["StudentID", "GradeClass", "pass"]  # adjust if your file uses different IDs

# Build feature matrix
X = df.drop(columns=[c for c in drop_cols if c in df.columns], errors="ignore")
y = df["pass"].astype(int)

# One-hot encode categoricals (object / category dtypes)
cat_cols = X.select_dtypes(include=["object", "category"]).columns
X = pd.get_dummies(X, columns=cat_cols, drop_first=True)

# Very basic NA handling: fill numeric NaNs with column median (keeps it simple & robust)
for col in X.columns:
    if X[col].dtype.kind in "biufc":  # numeric
        X[col] = X[col].fillna(X[col].median())
    else:
        X[col] = X[col].fillna("Unknown")

# ---------------------------------------------------
# ------------- TRAIN / TEST SPLIT ------------------
# ---------------------------------------------------
X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, random_state=42, stratify=y
)

# ---------------------------------------------------
# ------------- SCALE FEATURES ----------------------
# ---------------------------------------------------
scaler = StandardScaler(with_mean=False)
X_train_scaled = scaler.fit_transform(X_train)
X_test_scaled = scaler.transform(X_test)

# ---------------------------------------------------
# ------------- TRAIN MODEL -------------------------
# ---------------------------------------------------
clf = RandomForestClassifier(
    n_estimators=200,
    max_depth=None,
    random_state=42,
    n_jobs=-1,
    class_weight="balanced"
)
clf.fit(X_train_scaled, y_train)

# ---------------------------------------------------
# ------------- PREDICT & METRICS -------------------
# ---------------------------------------------------
y_pred = clf.predict(X_test_scaled)
acc = accuracy_score(y_test, y_pred)
print(f"Accuracy: {acc:.4f}\n")
print("Classification report (0=fail, 1=pass):\n")
print(classification_report(y_test, y_pred, zero_division=0))


# ---------------------------------------------------
# ------------- NEW: SAVE THE MODEL & SCALER --------
# ---------------------------------------------------
# Save the trained classifier
joblib.dump(clf, 'student_model.joblib')
print("\nModel saved to student_model.joblib")

# Save the scaler
joblib.dump(scaler, 'scaler.joblib')
print("Scaler saved to scaler.joblib")

# Save the feature names for the prediction API
feature_names = X.columns.tolist()
joblib.dump(feature_names, 'feature_names.joblib')
print("Feature names saved to feature_names.joblib")
# ---------------------------------------------------


# (The plotting code for confusion matrix and feature importances can remain the same)
# ...
