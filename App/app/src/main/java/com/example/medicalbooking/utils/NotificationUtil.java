package com.example.medicalbooking.utils;

import android.content.Context;
import android.util.Log;

import com.android.volley.VolleyError;
import com.example.medicalbooking.factory.Factory;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;

public class NotificationUtil {

    private static final String TAG = "NotificationUtil";
    private static final String FCM_ENDPOINT = "https://fcm.googleapis.com/v1/projects/medicalbooking-2d285/messages:send";
    private static final String NOTIFY_CREDENTIAL = "{\n" +
            "  \"type\": \"service_account\",\n" +
            "  \"project_id\": \"medicalbooking-2d285\",\n" +
            "  \"private_key_id\": \"725bd41a3be425b748796921112e45d97f203cd4\",\n" +
            "  \"private_key\": \"-----BEGIN PRIVATE KEY-----\\nMIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQDCR4YkDzuI6ZL9\\nvPCMK31+BZ1kcUEffV9FpjN07Q3bEDVGTITV4GAvnjFw49X+nWRCPwZECz4Urda0\\nwoeKnTv6fPKKeAYIp3cj4hmpj+mwoULwxuql+8k0LF0xhcMkDUhvWrcYv6NQbBnS\\nGSIjPI7TlMr2x/sp2xECQ0fb6BUe5OQV075czlaLsMbcbMq2UxP8ewckbiZGqGPV\\nFXZoaXAK4Z1HPH6O8htYwZYj/MGrxai312+DlODmU178ayJkAdiR+T7EwnLNFpr5\\ne1qJL/vcIFl0mtQHng7+Sa1I31zWZBvhILD6qib1VpPQoOAfUkL0BA9VGIZpdFOq\\nmqtYnMBXAgMBAAECggEAFLrOqy9S52og1zaJ+4gyb41y0gJW9AthFzdDhfuQqb9i\\nJ9pHUY42RS5zJmaxG+YNtMHbzcvd97/lc8vOlvGYXO29xXJGwTVOkZjGVeDiCwjn\\nRyC6bd6JWqn3LFm894OmpyG9/Vk0Da3ogryld1lhVgh/hZ3TWg/NZ06S2Xnl3bIC\\njA5WvPX+MQErHHoegcUAMUV9uL1TKxcfpn/nch7BA1IzDC6PwbyUBmCE7HVVuXbf\\np9VR4gZkMvcXD/3Bs+R8N5TFmM4qShqaEHeWx+ICVdU4n3ujJTXrYAJnlQKD7VK9\\nigaUD4xtLZyDlp47YXk+D+RVL9zv0Cgn5c+Pz7klxQKBgQDyJdeVo6KPqKqb+2mW\\nvMZ9IiMAi7HYQWfx2+d2Fwuit7vwQNcDFZ4Nm0hbmmhqdQI7bhRb25ahGUk98dgG\\n9715NNSKyVT6sTvwwbeq/Nd3bgefQYEUfwRzhC4VB5g639nfMxaA3m0iWes5loff\\nNwrTcXT1A1euK/ZRDHXNvut03QKBgQDNZKr5YhUH9ZDG26vfgPo6bgq4X4z9umNW\\nPmMH/6wj5vEXjI7XJmi6Zs5zBQolxlu1oDiQrmuRQtFx/JpOTciFQ4q83oJZ4Ng2\\nSX7s1SNY2lppVEPLf4GmVxl0tGvom+DEaOr5xZ20vk6D/7zJJopJyrNhHSK6/5si\\n/+Ka6bPswwKBgQDBzgHXFWnVexRZ1YY0DBD9NCY5mJUV1XuBOxTtEhLRACceanbs\\nVA/1KfRmxJWPpujLchY/UugjNh7Fwlu5b+0pJlx6XBt0rgegcRs0cjttrhXRo9bQ\\n9bw1THSphjOT43f4SWZYbC2C0d8Pb2h+AgrbIrKOK0ew8iSpx8Q9kPHYzQKBgCVk\\nTUgHViLTzt6VAU44MdXPUL5ODuHmO81ooCjFn/YNRhjuata6VFiS/MStxzInUWzY\\nVVPpnQWd73lb7k+RE49HQ4usynhIWbRQXv4Is12qqskAITN77AN3WdgIPJjlP98h\\n5p1AH7zW5H5dYWYRUR2r/EoSvs7iV8DgasWfBDV3AoGBANQlGQDzM4ZyhuPQmfpT\\nMCENPskGQDxAGJ6TuE5S309W39GJELCi2Qn3zeKla3+rOlXJ1Q3kOdaQRScH3nPN\\nh53lSy8nvqdfNeHpUt2y5DWZEvjmw4mYcyu6GdW3hMLv9bCt3oSF5KHBYieHWTJx\\naWshGQ4V29y4GgLLPTnwgPLV\\n-----END PRIVATE KEY-----\\n\",\n" +
            "  \"client_email\": \"firebase-adminsdk-fbsvc@medicalbooking-2d285.iam.gserviceaccount.com\",\n" +
            "  \"client_id\": \"114986729284384947693\",\n" +
            "  \"auth_uri\": \"https://accounts.google.com/o/oauth2/auth\",\n" +
            "  \"token_uri\": \"https://oauth2.googleapis.com/token\",\n" +
            "  \"auth_provider_x509_cert_url\": \"https://www.googleapis.com/oauth2/v1/certs\",\n" +
            "  \"client_x509_cert_url\": \"https://www.googleapis.com/robot/v1/metadata/x509/firebase-adminsdk-fbsvc%40medicalbooking-2d285.iam.gserviceaccount.com\",\n" +
            "  \"universe_domain\": \"googleapis.com\"\n" +
            "}\n";

    public static void initialize() {
        FirebaseMessaging.getInstance().getToken()
            .addOnCompleteListener(task -> {
                if(!task.isSuccessful()) {
                    Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                    return;
                }

                String token = task.getResult();
                Log.d(TAG, "Token: " + token);

                subscribe();
            });
    }

    public static void subscribe() {
        FirebaseMessaging.getInstance().subscribeToTopic(Factory.getCurrentUser().getFirebaseUid());
        FirebaseMessaging.getInstance().subscribeToTopic("MedicalNotice");
    }

    public static void unsubscribe() {
        if(Factory.getCurrentUser() != null) {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(Factory.getCurrentUser().getFirebaseUid());
            FirebaseMessaging.getInstance().unsubscribeFromTopic("MedicalNotice");
        }
    }

    // get OAuth2 access token from service account
    private static String getAccessToken(android.content.Context context) throws Exception {
        GoogleCredentials credentials = GoogleCredentials
                .fromStream(new ByteArrayInputStream(NOTIFY_CREDENTIAL.getBytes(StandardCharsets.UTF_8)))
                .createScoped(Collections.singletonList("https://www.googleapis.com/auth/cloud-platform"));
        credentials.refreshIfExpired();
        return credentials.getAccessToken().getTokenValue();
    }

    // send notification via FCM v1
    public static void sendNotification(final Context context, final String topic, final String body) {
        new Thread(() -> {
            try {
                String accessToken = getAccessToken(context);

                HttpRequest httpRequest = new HttpRequest(context);

                // Set headers
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                headers.put("Authorization", "Bearer " + accessToken);

                String notificationJsonString = "{\n" +
                        "    \"message\": {\n" +
                        "        \"topic\": \"" + topic + "\",\n" +
                        "        \"data\": {},\n" +
                        "        \"android\": {\n" +
                        "            \"priority\": \"high\",\n" +
                        "            \"notification\": {\n" +
                        "                \"click_action\": \"TOP_STORY_ACTIVITY\"\n" +
                        "            }\n" +
                        "        },\n" +
                        "        \"notification\": {\n" +
                        "            \"title\": \"Medical Booking\",\n" +
                        "            \"body\": \"" + body + "\"\n" +
                        "        }\n" +
                        "    }\n" +
                        "}";
                JSONObject notificationBody = new JSONObject(notificationJsonString);

                httpRequest.executeJsonRequest(
                        "POST",
                        FCM_ENDPOINT,
                        headers,
                        notificationBody,
                        new HttpRequest.JsonRequestCallback() {
                            @Override
                            public void onResponse(int statusCode, JSONObject response) {
                                try {
                                    Log.d(TAG, "Resp: " + response.toString());
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }

                            @Override
                            public void onErrorResponse(int statusCode, String response, VolleyError error) {
                                // No treatment exists yet → leave empty fields
                                Log.d(TAG, "Resp: " + response);
                            }
                        }
                );
            } catch (Exception e) {
               Log.e(TAG, "Error sending notification", e);
            }
        }).start();
    }

    public static void storeNotification(int userId, String title, String message, String type) {
        HttpRequest httpRequest = new HttpRequest(Factory.getCurrentActivity().getBaseContext());

        // Set headers
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
//        headers.put("authorization", Factory.getToken());

        // Prepare body
        JSONObject body = new JSONObject();
        try {
            body.put("user_id", userId);
            body.put("title", title);
            body.put("message", message);
            body.put("type", type);

        } catch (Exception e) {
            e.printStackTrace();
        }

        httpRequest.executeJsonRequest(
            "POST",
            Factory.getHostApi() + "/api/notifications/create",
            headers,
            body,
            new HttpRequest.JsonRequestCallback() {
                @Override
                public void onResponse(int statusCode, JSONObject response) {
                    try {
                        Log.d(TAG, "Resp: " + response.toString());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onErrorResponse(int statusCode, String response, VolleyError error) {
                    // No treatment exists yet → leave empty fields
                    Log.d(TAG, "Resp: " + response);
                }
            }
        );
    }
}
