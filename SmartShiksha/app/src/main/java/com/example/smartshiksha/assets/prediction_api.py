from flask import Flask, request, jsonify
import joblib
import pandas as pd
import numpy as np

# ---------------------------------------------------
# ------------- INITIALIZE FLASK APP ----------------
# ---------------------------------------------------
app = Flask(__name__)

# ---------------------------------------------------
# ------------- LOAD SAVED MODELS -------------------
# ---------------------------------------------------
try:
    # Load the trained model, scaler, and feature names
    clf = joblib.load('student_model.joblib')
    scaler = joblib.load('scaler.joblib')
    model_features = joblib.load('feature_names.joblib')
    print("Models and feature names loaded successfully.")
except FileNotFoundError as e:
    print(f"Error loading model files: {e}")
    print("Please ensure student_model.joblib, scaler.joblib, and feature_names.joblib are in the same directory.")
    clf = None
    scaler = None
    model_features = None

# ---------------------------------------------------
# ------------- PREDICTION ENDPOINT -----------------
# ---------------------------------------------------
@app.route('/predict', methods=['POST'])
def predict():
    # Ensure models were loaded correctly
    if not all([clf, scaler, model_features]):
        return jsonify({'error': 'Model not loaded. Check server logs.'}), 500

    try:
        # Get the JSON data sent from the Android app
        input_data = request.get_json()

        # Convert the incoming JSON to a pandas DataFrame
        input_df = pd.DataFrame([input_data])

        # --- CORRECTED: Data Preprocessing ---
        # 1. Start with a DataFrame of zeros that has all the columns the model expects.
        processed_df = pd.DataFrame(columns=model_features)
        processed_df.loc[0] = 0

        # 2. Fill in the values from the input data.
        for col, value in input_data.items():
            # --- FIX: Check for and skip any null/None values ---
            if value is None:
                continue

            # For categorical features, find the corresponding dummy column.
            dummy_col_name = f"{col}_{int(value)}"

            if col in processed_df.columns:
                # This handles non-categorical (continuous) features like GPA, Absences, etc.
                processed_df.at[0, col] = value
            elif dummy_col_name in processed_df.columns:
                # This handles the categorical features that were converted to dummies.
                processed_df.at[0, dummy_col_name] = 1

        # 3. Scale the data using the loaded scaler
        input_scaled = scaler.transform(processed_df)

        # --- Make Prediction ---
        # Predict the probability of passing (class 1)
        prediction_proba = clf.predict_proba(input_scaled)[:, 1]

        # Get the final prediction (0 or 1)
        prediction = clf.predict(input_scaled)[0]

        # --- Format Response ---
        result = {
            'prediction': 'Pass' if prediction == 1 else 'Fail',
            'probability': round(float(prediction_proba[0]) * 100, 2) # Convert to percentage
        }

        return jsonify(result)

    except Exception as e:
        # Log the error for debugging
        print(f"An error occurred during prediction: {e}")
        return jsonify({'error': str(e)}), 400

# ---------------------------------------------------
# ------------- RUN THE APP -------------------------
# ---------------------------------------------------
if __name__ == '__main__':
    # Use host='0.0.0.0' to make the API accessible from your local network (i.e., your phone)
    app.run(host='0.0.0.0', port=5000, debug=True)