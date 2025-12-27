import * as functions from "firebase-functions";
import * as admin from "firebase-admin";
import {Message} from "firebase-admin/messaging";

admin.initializeApp();

export const sendEmergencyBroadcast = functions.https.onCall(
  async (request) => {
    // Is the user logged in
    if (!request.auth) {
      throw new functions.https.HttpsError(
        "unauthenticated",
        "The function must be called while authenticated."
      );
    }

    const uid = request.auth.uid;

    // Is the user an ADMIN
    try {
      const userDoc = await admin
        .firestore()
        .collection("users")
        .doc(uid)
        .get();

      const userData = userDoc.data();

      // Check if role is 'ADMIN'
      if (!userData || userData.role !== "ADMIN") {
        throw new functions.https.HttpsError(
          "permission-denied",
          "Only Administrators can send emergency broadcasts."
        );
      }
    } catch (error) {
      console.error("Auth check failed:", error);
      throw new functions.https.HttpsError(
        "internal",
        "Failed to verify user permissions."
      );
    }

    const messageText = request.data.message;

    // Character Limit (Max 200)
    if (!messageText || messageText.length > 200) {
      throw new functions.https.HttpsError(
        "invalid-argument",
        "Emergency alerts must be under 200 characters."
      );
    }

    // Construct Payload
    const payload: Message = {
      notification: {
        title: "EMERGENCY ALERT",
        body: messageText,
      },
      android: {
        priority: "high",
        ttl: 600, // After 10 minutes, drop the message
        notification: {
          channelId: "emergency_channel",
          color: "#FF0000",
          sound: "default",
          defaultSound: true,
          priority: "max",
          visibility: "public",
          clickAction: "FLUTTER_NOTIFICATION_CLICK",
        },
      },
      topic: "emergency",
    };

    // Send Broadcast
    try {
      await admin.messaging().send(payload);
      return {success: true};
    } catch (error) {
      console.error("Broadcast failed:", error);
      throw new functions.https.HttpsError(
        "internal",
        "Failed to send broadcast"
      );
    }
  }
);
