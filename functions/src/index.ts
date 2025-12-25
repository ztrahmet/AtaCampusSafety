import * as functions from "firebase-functions";
import * as admin from "firebase-admin";
import {Message} from "firebase-admin/messaging";

admin.initializeApp();

export const sendEmergencyBroadcast = functions.https.onCall(
  async (request) => {
    // Security Check
    if (!request.auth) {
      throw new functions.https.HttpsError(
        "unauthenticated",
        "The function must be called while authenticated."
      );
    }

    const messageText = request.data.message;

    const payload: Message = {
      notification: {
        title: "EMERGENCY ALERT",
        body: messageText,
      },
      android: {
        priority: "high",
        notification: {
          channelId: "emergency_channel",
          color: "#FF0000",
          sound: "default",
        },
      },
      topic: "emergency",
    };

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
