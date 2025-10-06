package com.example.smartshiksha;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton; // <-- IMPORTANT: Changed from Button
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.smartshiksha.Adapters.ChatAdapter;
import com.example.smartshiksha.Models.ChatMessage;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ChatbotActivity extends AppCompatActivity {

    private RecyclerView recyclerViewChat;
    private EditText editTextMessage;
    private ImageButton buttonSend; // <-- IMPORTANT: Changed from Button
    private ChatAdapter chatAdapter;
    private List<ChatMessage> messageList = new ArrayList<>();
    private RequestQueue requestQueue;

    // SECURITY WARNING: Storing API keys directly in code is not recommended for production apps.
    // Consider moving this to a more secure location like local.properties.
    private static final String GEMINI_API_KEY = "AIzaSyCub1x6KjQx86_f1DYUPTNHkZYqavehia4";
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent?key=" + GEMINI_API_KEY;

    private static final String SYSTEM_INSTRUCTION = "You are 'Shiksha Sahayak', a friendly and helpful AI assistant for the SmartShiksha mobile app. " +
            "Your main goal is to help users understand and use the app's features effectively.\n\n" +
            "The current date is Friday, August 22, 2025. The user is located in Kurunegala, Sri Lanka.\n\n" +
            "Here is a detailed breakdown of the app's features for each user type:\n\n" +
            "**For Teachers:**\n" +
            "- **Dashboard:** Your main screen shows your assigned class, the total number of students, and a rotating card of upcoming school events.\n" +
            "- **Manage Students:** You can view a list of all students in your class.\n" +
            "- **Record Attendance:** You can take daily attendance for your class.\n" +
            "- **Manage Marks:** You can enter and update exam marks for your students.\n" +
            "- **Manage Homework:** You can create new homework assignments, view existing ones, and specify due dates.\n" +
            "- **Manage Events:** You can create and manage school-wide or class-specific events, which will appear on the dashboards of students and parents in that class.\n\n" +
            "**For Students:**\n" +
            "- **Dashboard:** Your dashboard welcomes you and shows a rotating card with upcoming events relevant to your class.\n" +
            "- **View Homework:** You can see a list of all homework assignments, including their descriptions and due dates.\n" +
            "- **View Marks:** You can check your marks for various subjects and exams.\n" +
            "- **View Attendance:** You can see your own attendance record.\n\n" +
            "**For Parents:**\n" +
            "- **Dashboard:** Your dashboard welcomes you and shows information about your assigned child, their teacher, and upcoming events for their class.\n" +
            "- **Assigning a Child:** To connect to your child's profile, tap the 'Assign Child' button and enter the unique admission number provided by the school.\n" +
            "- **View Child's Academics:** You can view your child's homework, marks, and attendance records.\n" +
            "- **Contact Teacher:** You can find the contact details of your child's assigned teacher.\n" +
            "- **Fee Payments:** The app allows you to manage school fee payments and view your payment history.\n\n" +
            "When answering, be concise and clear. If a user asks how to do something, provide simple, step-by-step instructions based on these features. Politely decline to answer any questions that are not related to the SmartShiksha app or its features.";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        // --- NEW: Setup Toolbar ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        recyclerViewChat = findViewById(R.id.recyclerViewChat);
        editTextMessage = findViewById(R.id.editTextMessage);
        buttonSend = findViewById(R.id.buttonSend); // This is now an ImageButton

        requestQueue = Volley.newRequestQueue(this);

        // Setup RecyclerView
        chatAdapter = new ChatAdapter(messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerViewChat.setLayoutManager(layoutManager);
        recyclerViewChat.setAdapter(chatAdapter);

        buttonSend.setOnClickListener(v -> {
            String messageText = editTextMessage.getText().toString().trim();
            if (!messageText.isEmpty()) {
                sendMessage(messageText);
            }
        });
    }

    private void sendMessage(String messageText) {
        // Add user message to the list
        messageList.add(new ChatMessage(messageText, true));
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        recyclerViewChat.scrollToPosition(messageList.size() - 1);
        editTextMessage.setText("");

        // Add a "typing..." indicator
        messageList.add(new ChatMessage("Typing...", false));
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        recyclerViewChat.scrollToPosition(messageList.size() - 1);

        JSONObject requestBody = new JSONObject();
        try {
            JSONObject systemInstruction = new JSONObject();
            JSONArray systemParts = new JSONArray();
            JSONObject systemTextPart = new JSONObject();
            systemTextPart.put("text", SYSTEM_INSTRUCTION);
            systemParts.put(systemTextPart);
            systemInstruction.put("parts", systemParts);
            requestBody.put("systemInstruction", systemInstruction);

            JSONArray contents = new JSONArray();
            JSONObject partsContainer = new JSONObject();
            JSONArray parts = new JSONArray();
            JSONObject textPart = new JSONObject();
            textPart.put("text", messageText);
            parts.put(textPart);
            partsContainer.put("parts", parts);
            contents.put(partsContainer);
            requestBody.put("contents", contents);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, GEMINI_API_URL, requestBody,
                response -> {
                    // Remove "typing..." indicator
                    if (!messageList.isEmpty() && messageList.get(messageList.size() - 1).getMessage().equals("Typing...")) {
                        messageList.remove(messageList.size() - 1);
                        chatAdapter.notifyItemRemoved(messageList.size());
                    }

                    try {
                        String botResponse = response.getJSONArray("candidates")
                                .getJSONObject(0)
                                .getJSONObject("content")
                                .getJSONArray("parts")
                                .getJSONObject(0)
                                .getString("text");

                        // Add bot response to the list
                        messageList.add(new ChatMessage(botResponse.trim(), false));
                        chatAdapter.notifyItemInserted(messageList.size() - 1);
                        recyclerViewChat.scrollToPosition(messageList.size() - 1);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        addErrorMessage("Error parsing response.");
                    }
                },
                error -> {
                    // Remove "typing..." indicator
                    if (!messageList.isEmpty() && messageList.get(messageList.size() - 1).getMessage().equals("Typing...")) {
                        messageList.remove(messageList.size() - 1);
                        chatAdapter.notifyItemRemoved(messageList.size());
                    }

                    String errorMessage = "API Error";
                    if (error.networkResponse != null) {
                        errorMessage += ": " + error.networkResponse.statusCode;
                        Log.e("ChatbotAPI", "Error Response Code: " + error.networkResponse.statusCode);
                    } else if (error.getMessage() != null) {
                        errorMessage += ": " + error.getMessage();
                    }
                    Log.e("ChatbotAPI", "Volley error", error);

                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                    addErrorMessage("Sorry, I couldn't get a response.");
                });

        requestQueue.add(jsonObjectRequest);
    }

    private void addErrorMessage(String message) {
        messageList.add(new ChatMessage(message, false));
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        recyclerViewChat.scrollToPosition(messageList.size() - 1);
    }
}
